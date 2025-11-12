<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Бронирования</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
<div class="container">

	<div style="margin-top: 40px; text-align: center;">
	    <a href="${pageContext.request.contextPath}/" 
	       style="display: inline-block; padding: 12px 28px; background: #3498db; color: white; 
	              text-decoration: none; font-weight: 600; border-radius: 8px; 
	              transition: background 0.2s; box-shadow: 0 3px 10px rgba(52,152,219,0.2);">
	        На главную
	    </a>
	</div>
	
    <h1>Бронирования</h1>

    <!-- ОШИБКА ПРИ ДОБАВЛЕНИИ -->
    <c:if test="${not empty addError}">
        <div class="error">${addError}</div>
    </c:if>

    <!-- ФОРМА ДОБАВЛЕНИЯ -->
    <form method="post" action="bookings" class="add-form">
        <input type="hidden" name="action" value="save">
        <select name="clientId" required>
            <option value="">-- Выберите клиента --</option>
            <c:forEach var="c" items="${clients}">
                <option value="${c.clientId}"
                        ${tempAddBooking != null && tempAddBooking.client != null && tempAddBooking.client.clientId == c.clientId ? 'selected' : ''}>
                    ${c.fullName} (${c.phone})
                </option>
            </c:forEach>
        </select>
        <select name="hotelRoomId" required>
            <option value="">-- Выберите номер --</option>
            <c:forEach var="r" items="${rooms}">
                <option value="${r.hotelRoomId}"
                        ${tempAddBooking != null && tempAddBooking.hotelRoom != null && tempAddBooking.hotelRoom.hotelRoomId == r.hotelRoomId ? 'selected' : ''}>
                    ${r.roomNumber} (вместимость: ${r.capacity})
                </option>
            </c:forEach>
        </select>
        <input type="date" name="dateIn" required
               value="${tempAddBooking != null && tempAddBooking.dateIn != null ? tempAddBooking.dateIn.toLocalDate() : ''}">
        <input type="date" name="dateOut" required
               value="${tempAddBooking != null && tempAddBooking.dateOut != null ? tempAddBooking.dateOut.toLocalDate() : ''}">
        <button type="submit">Забронировать</button>
    </form>

    <!-- СПИСОК БРОНИРОВАНИЙ -->
    <table>
        <tr>
            <th>ID</th>
            <th>Клиент</th>
            <th>Номер</th>
            <th>Заезд</th>
            <th>Выезд</th>
            <th>Действия</th>
        </tr>
        <c:forEach var="b" items="${pagination.items}">
            <tr>
                <td>${b.bookingId}</td>
                <td>${b.client != null ? b.client.fullName : '—'}</td>
                <td>${b.hotelRoom != null ? b.hotelRoom.roomNumber : '—'}</td>
                <td>${b.dateIn.toLocalDate()}</td>
                <td>${b.dateOut.toLocalDate()}</td>
                <td class="actions">
                    <a href="#" onclick="openEditModal(${b.bookingId},
                        ${b.client != null ? b.client.clientId : 'null'},
                        ${b.hotelRoom != null ? b.hotelRoom.hotelRoomId : 'null'},
                        '${b.dateIn.toLocalDate()}', '${b.dateOut.toLocalDate()}'); return false;">Изменить</a>
                    <a href="bookings?action=delete&id=${b.bookingId}"
                       onclick="return confirm('Удалить бронирование?');">Удалить</a>
                </td>
            </tr>
        </c:forEach>
    </table>
    
    <!-- ПАГИНАЦИЯ — РАБОЧАЯ ВЕРСИЯ -->
	<div class="pagination">
	    <!-- Кнопка: Первая -->
	    <c:choose>
	        <c:when test="${currentPage == 1 || pagination.totalPages <= 1}">
	            <span>« Первая</span>
	        </c:when>
	        <c:otherwise>
	            <a href="?page=1&size=${pageSize}">« Первая</a>
	        </c:otherwise>
	    </c:choose>
	
	    <!-- Кнопка: Предыдущая -->
	    <c:choose>
	        <c:when test="${pagination.hasPrevious}">
	            <a href="?page=${currentPage - 1}&size=${pageSize}">‹ Предыдущая</a>
	        </c:when>
	        <c:otherwise>
	            <span>‹ Предыдущая</span>
	        </c:otherwise>
	    </c:choose>
	
	    <!-- Текущая страница -->
	    <span style="color: #2c3e50; margin: 0 10px;">
	        Страница <strong>${currentPage}</strong> из <strong>${pagination.totalPages}</strong>
	    </span>
	
	    <!-- Поле ввода + кнопка -->
	    <div style="display: inline-flex; align-items: center; gap: 6px;">
	        <input type="number"
	               id="pageInput"
	               min="1"
	               max="${pagination.totalPages}"
	               placeholder="№"
	               style="width: 60px; padding: 6px 8px; font-size: 14px; border: 1px solid #ccc; border-radius: 4px; text-align: center;"
	               onkeypress="if(event.key==='Enter') goToPage(${pagination.totalPages})">
	        <button type="button"
	                onclick="goToPage(${pagination.totalPages})"
	                style="padding: 6px 12px; background: #27ae60; color: white; border: none; border-radius: 4px; font-size: 14px; cursor: pointer;">
	            Перейти
	        </button>
	    </div>
	
	    <!-- Кнопка: Следующая -->
	    <c:choose>
	        <c:when test="${pagination.hasNext}">
	            <a href="?page=${currentPage + 1}&size=${pageSize}">Следующая ›</a>
	        </c:when>
	        <c:otherwise>
	            <span>Следующая ›</span>
	        </c:otherwise>
	    </c:choose>
	
	    <!-- Кнопка: Последняя -->
	    <c:choose>
	        <c:when test="${currentPage == pagination.totalPages || pagination.totalPages <= 1}">
	            <span>Последняя »</span>
	        </c:when>
	        <c:otherwise>
	            <a href="?page=${pagination.totalPages}&size=${pageSize}">Последняя »</a>
	        </c:otherwise>
	    </c:choose>
	</div>
</div>

<!-- МОДАЛЬНОЕ ОКНО РЕДАКТИРОВАНИЯ -->
<div id="editModal" class="modal" style="display: ${showEditModal == true ? 'flex' : 'none'};">
    <div class="modal-content">
        <span class="close" onclick="closeEditModal()">×</span>
        <div class="modal-header">Редактирование бронирования</div>

        <c:if test="${not empty modalError}">
            <p style="color: #c0392b; background: #fdf2f2; padding: 12px; border-radius: 6px; margin: 12px 0; border: 1px solid #f5c6cb;">
                ${modalError}
            </p>
        </c:if>

        <form method="post" action="bookings" id="editForm">
            <input type="hidden" name="action" value="save">
            <input type="hidden" name="id" id="editId" value="${booking.bookingId}">
            <div class="modal-body">
                <select name="clientId" id="editClientId" required>
                    <option value="">-- Выберите клиента --</option>
                    <c:forEach var="c" items="${clients}">
                        <option value="${c.clientId}"
                                ${booking.client != null && booking.client.clientId == c.clientId ? 'selected' : ''}>
                            ${c.fullName} (${c.phone})
                        </option>
                    </c:forEach>
                </select>
                <select name="hotelRoomId" id="editHotelRoomId" required>
                    <option value="">-- Выберите номер --</option>
                    <c:forEach var="r" items="${rooms}">
                        <option value="${r.hotelRoomId}"
                                ${booking.hotelRoom != null && booking.hotelRoom.hotelRoomId == r.hotelRoomId ? 'selected' : ''}>
                            ${r.roomNumber} (вместимость: ${r.capacity})
                        </option>
                    </c:forEach>
                </select>
                <input type="date" name="dateIn" id="editDateIn"
                       value="${booking.dateIn != null ? booking.dateIn.toLocalDate() : ''}" required>
                <input type="date" name="dateOut" id="editDateOut"
                       value="${booking.dateOut != null ? booking.dateOut.toLocalDate() : ''}" required>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn-save">Сохранить</button>
                <button type="button" class="btn-cancel" onclick="closeEditModal()">Отмена</button>
            </div>
        </form>
    </div>
</div>

<!-- ТОСТ -->
<div id="toast" class="toast" style="display: none;">
    <div class="toast-content">
        <span id="toastMessage"></span>
        <span class="toast-close" onclick="closeToast()">×</span>
    </div>
</div>

<script>
    function openEditModal(id, clientId, hotelRoomId, dateIn, dateOut) {
        document.getElementById('editId').value = id;
        document.getElementById('editClientId').value = clientId;
        document.getElementById('editHotelRoomId').value = hotelRoomId;
        document.getElementById('editDateIn').value = dateIn;
        document.getElementById('editDateOut').value = dateOut;
        document.getElementById('editModal').style.display = 'flex';
    }

    function closeEditModal() {
        document.getElementById('editModal').style.display = 'none';
    }

    window.onclick = function(event) {
        const modal = document.getElementById('editModal');
        if (event.target === modal) closeEditModal();
    }

    function showToast(message) {
        const toast = document.getElementById('toast');
        const msg = document.getElementById('toastMessage');
        msg.textContent = message;
        toast.style.display = 'block';
        setTimeout(() => { if (toast.style.display === 'block') closeToast(); }, 4000);
    }

    function closeToast() {
        document.getElementById('toast').style.display = 'none';
    }

    <c:if test="${showEditModal == true}">
        window.onload = function() { document.getElementById('editModal').style.display = 'flex'; };
    </c:if>

    <c:if test="${not empty deleteError}">
        window.onload = function() { showToast("${deleteError}"); };
    </c:if>
    
 // === ПАГИНАЦИЯ: ПЕРЕХОД ПО НОМЕРУ СТРАНИЦЫ ===
    function goToPage(totalPages) {
        const input = document.getElementById('pageInput');
        let page = parseInt(input.value, 10);

        if (isNaN(page) || input.value.trim() === '') {
            input.value = '';
            return;
        }

        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        if (page === ${currentPage}) {
            input.value = '';
            return;
        }

        window.location.href = '?page=' + page + '&size=${pageSize}';
    }

    // Очистка поля при фокусе
    const pageInput = document.getElementById('pageInput');
    if (pageInput) {
        pageInput.addEventListener('focus', function() {
            this.value = '';
        });
    }
</script>
</body>
</html>