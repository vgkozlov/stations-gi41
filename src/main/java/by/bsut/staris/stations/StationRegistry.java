package by.bsut.staris.stations;

import java.util.List;
import java.util.Comparator;
import java.util.Optional;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Справочник станций Гомельского отделения Белорусской железной дороги. */
public final class StationRegistry {

    private final List<Station> stations;

    public StationRegistry() {
        this.stations = List.of(
                new Station("Гомель-Пассажирский", Line.GOMEL_ZHLOBIN, StationType.PASSENGER, 0),
                new Station("Демехи", Line.GOMEL_KALINKOVICHI, StationType.INTERMEDIATE, 57),
                new Station("Житковичи", Line.GOMEL_LUNINETS, StationType.INTERMEDIATE, 238),
                new Station("Калинковичи", Line.GOMEL_KALINKOVICHI, StationType.DIVISIONAL, 125),
                new Station("Василевичи", Line.GOMEL_KALINKOVICHI, StationType.INTERMEDIATE, 86),
                new Station("Тереховка", Line.GOMEL_BAKHMACH, StationType.INTERMEDIATE, 43),
                new Station("Уза", Line.GOMEL_ZHLOBIN, StationType.INTERMEDIATE, 23),
                new Station("Словечно", Line.GOMEL_KALINKOVICHI, StationType.INTERMEDIATE, 194),
                new Station("Гомель-Сортировочный", Line.GOMEL_ZHLOBIN, StationType.MARSHALLING, 6),
                new Station("Светлогорск-на-Березине", Line.ZHLOBIN_KALINKOVICHI, StationType.INTERMEDIATE, 124),
                new Station("Буда-Кошелёвская", Line.GOMEL_ZHLOBIN, StationType.INTERMEDIATE, 45),
                new Station("Носовичи", Line.GOMEL_BAKHMACH, StationType.INTERMEDIATE, 26),
                new Station("Хойники", Line.VASILEVICHI_KHOYNIKI, StationType.INTERMEDIATE, 130),
                new Station("Мозырь", Line.GOMEL_KALINKOVICHI, StationType.DIVISIONAL, 148),
                new Station("Жлобин", Line.GOMEL_ZHLOBIN, StationType.DIVISIONAL, 86),
                new Station("Добруш", Line.GOMEL_BRYANSK, StationType.INTERMEDIATE, 25)
                // новые станции добавляются в конец списка
        );
    }

    public StationRegistry(List<Station> stations) {
        this.stations = List.copyOf(stations);
    }

    /** Возвращает все станции справочника. */
    public List<Station> all() {
        return stations;
    }

    public String toMarkdownTable() {
        StringBuilder table = new StringBuilder();
        table.append("| Станция | Направление | Тип | Расстояние от Гомеля, км |\n");
        table.append("| --- | --- | --- | --- |\n");
        for (Station station : stations) {
            table.append("| ").append(escapeCell(station.name()))
                    .append(" | ").append(escapeCell(station.line().name()))
                    .append(" | ").append(escapeCell(station.type().name()))
                    .append(" | ").append(station.distanceFromGomelKm())
                    .append(" |\n");
        }
        return table.toString();
    }

    static String escapeCell(String value) {
        return value.replace("\r", " ")
                .replace("\n", " ")
                .replace("|", "\\|");
    }

    /** Возвращает самую удалённую от Гомеля станцию. */
    public Optional<Station> farthest() {
        return stations.stream()
                .max(Comparator.comparingInt(Station::distanceFromGomelKm));
    }

    /**
     * Ищет станцию по полному наименованию без учёта регистра и пробелов по краям.
     *
     * @return найденная станция или {@link Optional#empty()}, если имя неизвестно,
     *         пусто или равно {@code null}
     */
    public Optional<Station> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        String normalizedName = name.strip();
        return stations.stream()
                .filter(station -> station.name().equalsIgnoreCase(normalizedName))
                .findFirst();
    }

    /**
     * Возвращает наименования станций с заданным префиксом без учёта регистра,
     * в алфавитном порядке.
     *
     * @throws IllegalArgumentException если {@code prefix} равен {@code null}
     */
    public List<String> namesStartingWith(String prefix) {
        if (prefix == null) {
            throw new IllegalArgumentException("Префикс не задан");
        }
        return stations.stream()
                .map(Station::name)
                .filter(name -> name.regionMatches(true, 0, prefix, 0, prefix.length()))
                .sorted()
                .toList();
    }

    /**
     * Возвращает модуль разности расстояний для станций одного направления.
     *
     * @throws IllegalArgumentException если станция неизвестна или направления станций различаются
     */
    public int distanceBetween(String a, String b) {
        Station stationA = findByName(a)
                .orElseThrow(() -> new IllegalArgumentException("Станция не найдена: " + a));
        Station stationB = findByName(b)
                .orElseThrow(() -> new IllegalArgumentException("Станция не найдена: " + b));

        if (stationA.line() != stationB.line()) {
            throw new IllegalArgumentException("Станции относятся к разным направлениям");
        }

        return Math.abs(stationA.distanceFromGomelKm() - stationB.distanceFromGomelKm());
    }

    /**
     * Возвращает число станций по направлениям.
     * Направления без станций в результат не включаются.
     */
    public Map<Line, Long> countByLine() {
        return stations.stream()
                .collect(Collectors.groupingBy(
                        Station::line,
                        () -> new EnumMap<>(Line.class),
                        Collectors.counting()));
    }

    /**
     * Возвращает список станций по заданному направлению.
     */
    public List<Station> findByLine(Line line) {
        if (line == null) {
            throw new IllegalArgumentException("Направление не задано");
        }
        return stations.stream()
                .filter(station -> station.line() == line)
                .toList();
    }

    /**
     * Возвращает станции, расположенные на расстоянии не более maxKm
     * километров от Гомеля.
     *
     * @throws IllegalArgumentException если maxKm отрицательный
     */
    public List<Station> withinRadius(int maxKm) {
        if (maxKm < 0) {
            throw new IllegalArgumentException("Радиус не может быть отрицательным");
        }

        return stations.stream()
                .filter(station -> station.distanceFromGomelKm() <= maxKm)
                .toList();
    }
    /**
     * Возвращает станции заданного типа.
     *
     * @throws IllegalArgumentException если {@code type} равен {@code null}
     */
    public List<Station> findByType(StationType type) {
        if (type == null) {
            throw new IllegalArgumentException("Тип не задан");
        }
        return stations.stream()
                .filter(station -> station.type() == type)
                .toList();
    }

    /**
     * Возвращает станции, отсортированные по расстоянию от Гомеля,
     * при равенстве расстояния — по наименованию.
     */
    public List<Station> sortedByDistance() {
        return stations.stream()
                .sorted(Comparator.comparingInt(Station::distanceFromGomelKm)
                        .thenComparing(Station::name))
                .toList();
    }

    // новые методы добавляются в конец класса
}