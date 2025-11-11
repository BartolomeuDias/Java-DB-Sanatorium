<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Редактирование клиента</title></head>
<body>
<h1>${client.clientId == null ? 'Новый клиент' : 'Редактирование'}</h1>

<form method="post" action="clients">
    <input type="hidden" name="action" value="save">
    <c:if test="${client.clientId != null}">
        <input type="hidden" name="id" value="${client.clientId}">
    </c:if>

    <p>ФИО: <input type="text" name="fullName" value="${client.fullName}" required></p>
    <p>Дата рождения: <input type="date" name="birthDate"
            value="${client.birthDate != null ? client.birthDate.toString() : ''}"></p>
    <p>Телефон: <input type="text" name="phone" value="${client.phone}" required></p>
    <p>Email: <input type="email" name="email" value="${client.email}"></p>

    <button type="submit">Сохранить</button>
    <a href="clients">Отмена</a>
</form>

<c:if test="${not empty error}">
    <p style="color:red">${error}</p>
</c:if>
</body>
</html>