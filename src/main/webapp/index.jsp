<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Санаторий - Главная</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="container mt-5">
    <h1 class="text-center mb-4">Система управления санаторием</h1>
    <div class="list-group">
        <a href="${pageContext.request.contextPath}/clients" class="list-group-item list-group-item-action">Клиенты</a>
        <a href="${pageContext.request.contextPath}/hotel-rooms" class="list-group-item list-group-item-action">Номера отеля</a>
        <a href="${pageContext.request.contextPath}/bookings" class="list-group-item list-group-item-action">Бронирования</a>
        <a href="${pageContext.request.contextPath}/staff" class="list-group-item list-group-item-action">Персонал</a>
        <a href="${pageContext.request.contextPath}/procedures" class="list-group-item list-group-item-action">Процедуры</a>
        <a href="${pageContext.request.contextPath}/room-procedures" class="list-group-item list-group-item-action">Комнаты для процедур</a>
        <a href="${pageContext.request.contextPath}/procedure-schedule" class="list-group-item list-group-item-action">Расписание процедур</a>
    </div>
</div>
</body>
</html>