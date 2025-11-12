<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Клиенты санатория</title>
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
    
    <h1>Клиенты санатория</h1>

    <!-- ОШИБКА ПРИ ДОБАВЛЕНИИ -->
    <c:if test="${not empty addError}">
        <div class="error">${addError}</div>
    </c:if>

    <!-- ФОРМА ДОБАВЛЕНИЯ -->
    <form method="post" action="clients" class="add-form">
        <input type="hidden" name="action" value="save">
        <input type="text" name="fullName" placeholder="ФИО" required
               value="${tempAddClient != null ? tempAddClient.fullName : ''}">
        <input type="date" name="birthDate"
               value="${tempAddClient != null && tempAddClient.birthDate != null ? tempAddClient.birthDate.toLocalDate() : ''}">
        <input type="text" name="phone" placeholder="Телефон" required
               value="${tempAddClient != null ? tempAddClient.phone : ''}">
        <input type="email" name="email" placeholder="Email"
               value="${tempAddClient != null ? tempAddClient.email : ''}">
        <button type="submit">Добавить клиента</button>
    </form>

    <!-- СПИСОК КЛИЕНТОВ -->
    <table>
        <tr>
            <th>ID</th>
            <th>ФИО</th>
            <th>Дата рождения</th>
            <th>Телефон</th>
            <th>Email</th>
            <th>Действия</th>
        </tr>
        <c:forEach var="c" items="${pagination.items}">
            <tr>
                <td>${c.clientId}</td>
                <td>${c.fullName}</td>
                <td>${c.birthDate != null ? c.birthDate.toLocalDate() : '—'}</td>
                <td>${c.phone}</td>
                <td>${c.email}</td>
                <td class="actions">
                    <a href="#" onclick="openEditModal(${c.clientId}, '${c.fullName}', 
                        '${c.birthDate != null ? c.birthDate.toLocalDate() : ''}', 
                        '${c.phone}', '${c.email}'); return false;">Изменить</a>
                    <a href="clients?action=delete&id=${c.clientId}"
                       onclick="return confirm('Удалить клиента?');">Удалить</a>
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
        <div class="modal-header">Редактирование клиента</div>

        <c:if test="${not empty modalError}">
            <p style="color: #c0392b; background: #fdf2f2; padding: 12px; border-radius: 6px; margin: 12px 0; border: 1px solid #f5c6cb;">
                ${modalError}
            </p>
        </c:if>

        <form method="post" action="clients" id="editForm">
            <input type="hidden" name="action" value="save">
            <input type="hidden" name="id" id="editId" value="${client.clientId}">
            <div class="modal-body">
                <input type="text" name="fullName" id="editFullName" placeholder="ФИО"
                       value="${client.fullName}" required>
                <input type="date" name="birthDate" id="editBirthDate"
                       value="${client.birthDate != null ? client.birthDate.toLocalDate() : ''}">
                <input type="text" name="phone" id="editPhone" placeholder="Телефон"
                       value="${client.phone}" required>
                <input type="email" name="email" id="editEmail" placeholder="Email"
                       value="${client.email}">
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn-save">Сохранить</button>
                <button type="button" class="btn-cancel" onclick="closeEditModal()">Отмена</button>
            </div>
        </form>
    </div>
</div>

<!-- ТОСТ-УВЕДОМЛЕНИЕ -->
<div id="toast" class="toast" style="display: none;">
    <div class="toast-content">
        <span id="toastMessage"></span>
        <span class="toast-close" onclick="closeToast()">×</span>
    </div>
</div>

<script>
    // === МОДАЛЬНЫЕ ОКНА И ТОСТЫ (оставь как есть) ===
    function openEditModal(id, fullName, birthDate, phone, email) {
        document.getElementById('editId').value = id;
        document.getElementById('editFullName').value = fullName;
        document.getElementById('editBirthDate').value = birthDate;
        document.getElementById('editPhone').value = phone;
        document.getElementById('editEmail').value = email;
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

        // Если пусто — не делаем ничего
        if (isNaN(page) || input.value.trim() === '') {
            input.value = '';
            return;
        }

        // Ограничиваем диапазон
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        // Если та же страница — не переходим
        if (page === ${currentPage}) {
            input.value = '';
            return;
        }

        // Переход
        window.location.href = '?page=' + page + '&size=${pageSize}';
    }

    // Очистка поля при фокусе
    document.getElementById('pageInput').addEventListener('focus', function() {
        this.value = '';
    });

    // При потере фокуса — ничего не возвращаем
    document.getElementById('pageInput').addEventListener('blur', function() {
        if (this.value.trim() === '') {
            this.placeholder = '№';
        }
    });
    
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