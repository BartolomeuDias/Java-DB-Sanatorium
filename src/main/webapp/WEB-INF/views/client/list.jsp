<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Клиенты</title></head>
<body>
<h1>Клиенты</h1>

<c:if test="${not empty error}">
    <p style="color:red">${error}</p>
</c:if>

<a href="clients?action=edit">Добавить клиента</a>

<table border="1">
    <tr>
        <th>ID</th>
        <th>ФИО</th>
        <th>Телефон</th>
        <th>Email</th>
        <th>Действия</th>
    </tr>
    <c:forEach var="client" items="${clients}">
        <tr>
            <td>${client.clientId}</td>
            <td>${client.fullName}</td>
            <td>${client.phone}</td>
            <td>${client.email}</td>
            <td>
                <a href="clients?action=edit&id=${client.clientId}">Изменить</a> |
                <a href="clients?action=delete&id=${client.clientId}"
                   onclick="return confirm('Удалить?')">Удалить</a>
            </td>
        </tr>
    </c:forEach>
</table>
</body>
</html>