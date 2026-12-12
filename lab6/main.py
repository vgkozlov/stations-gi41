from fastapi import FastAPI, HTTPException, status
from pydantic import BaseModel
from typing import List, Optional

app = FastAPI(
    title="Transport Microservice API",
    description="API для управления транспортными маршрутами (Лабораторная работа №6)",
    version="1.0.0"
)

class Route(BaseModel):
    id: int
    name: str
    transport_type: str
    duration_minutes: int

class RouteCreate(BaseModel):
    name: str
    transport_type: str
    duration_minutes: int

# In-memory хранилище данных
routes_db = [
    Route(id=1, name="Гомель - Минск", transport_type="Поезд", duration_minutes=180),
    Route(id=2, name="Минск - Брест", transport_type="Электропоезд", duration_minutes=240)
]

@app.get("/api/v1/routes/", response_model=List[Route], status_code=status.HTTP_200_OK)
def get_routes():
    """Получение списка всех объектов маршрутов"""
    return routes_db

@app.get("/api/v1/routes/{route_id}", response_model=Route, status_code=status.HTTP_200_OK)
def get_route(route_id: int):
    """Получение детальной информации о маршруте по ID"""
    for route in routes_db:
        if route.id == route_id:
            return route
    raise HTTPException(status_code=404, detail="Маршрут не найден")

@app.post("/api/v1/routes/", response_model=Route, status_code=status.HTTP_201_CREATED)
def create_route(route_data: RouteCreate):
    """Создание нового маршрута"""
    new_id = max([r.id for r in routes_db], default=0) + 1
    new_route = Route(
        id=new_id,
        name=route_data.name,
        transport_type=route_data.transport_type,
        duration_minutes=route_data.duration_minutes
    )
    routes_db.append(new_route)
    return new_route

@app.delete("/api/v1/routes/{route_id}", status_code=status.HTTP_200_OK)
def delete_route(route_id: int):
    """Удаление маршрута по ID"""
    for i, route in enumerate(routes_db):
        if route.id == route_id:
            routes_db.pop(i)
            return {"message": "Маршрут успешно удален", "id": route_id}
    raise HTTPException(status_code=404, detail="Маршрут не найден")
