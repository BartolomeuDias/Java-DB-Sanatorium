<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Процедуры</title>
    <style>
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; margin: 30px; background: #f4f6f9; color: #333; }
        h1 { color: #2c3e50; text-align: center; margin-bottom: 30px; font-weight: 600; }
        .container { max-width: 1100px; margin: 0 auto; }

        .add-form {
            background: #ffffff; padding: 22px; border-radius: 12px; box-shadow: 0 3px 15px rgba(0,0,0,0.08);
            margin-bottom: 30px; display: flex; gap: 12px; flex-wrap: wrap; align-items: center;
            border: 1px solid #e0e0e0;
        }
        .add-form input {
            padding: 11px 14px; font-size: 16px; border: 1px solid #ccc; border-radius: 6px;
            transition: border 0.2s, box-shadow 0.2s;
        }
        .add-form input:focus {
            outline: none; border-color: #3498db; box-shadow: 0 0 0 3px rgba(52,152,219,0.15);
        }
        .add-form input[type="text"] { width: 250px; }
        .add-form input[type="number"] { width: 120px; }
        .add-form button {
            background: #27ae60; color: white; border: none; padding: 12px 28px;
            font-size: 16px; font-weight: 600; border-radius: 6px; cursor: pointer;
            transition: background 0.2s;
        }
        .add-form button:hover { background: #219653; }

        .error {
            background: #e74c3c; color: white; padding: 14px; border-radius: 8px;
            margin: 15px 0; text-align: center; font-weight: 500; box-shadow: 0 2px 8px rgba(231,76,60,0.2);
        }

        table { width: 100%; border-collapse: collapse; background: white; box-shadow: 0 3px 15px rgba(0,0,0,0.08); border-radius: 10px; overflow: hidden; }
        th { background: #34495e; color: #ecf0f1; padding: 16px 14px; text-align: left; font-weight: 600; }
        td { padding: 14px; border-bottom: 1px solid #eee; }
        tr:hover { background: #f8f9fa; }
        .actions a {
            color: #2980b9; text-decoration: none; margin-right: 14px; font-weight: 600;
            transition: color 0.2s;
        }
        .actions a:hover { color: #1a6ca8; text-decoration: underline; }

        /* Модальное окно */
        .modal {
            display: none; position: fixed; z-index: 1000; left: 0; top: 0;
            width: 100%; height: 100%; background-color: rgba(0,0,0,0.55);
            justify-content: center; align-items: center; padding: 20px;
        }
        .modal-content {
            background: white; padding: 28px; border-radius: 12px; width: 100%; max-width: 520px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2); position: relative; animation: modalFadeIn 0.3s ease-out;
        }
        @keyframes modalFadeIn {
            from { opacity: 0; transform: translateY(-20px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .modal-header { font-size: 21px; font-weight: 600; margin-bottom: 18px; color: #2c3e50; }
        .modal-body input {
            width: 100%; padding: 12px 14px; margin: 10px 0; border: 1px solid #ddd; border-radius: 6px;
            font-size: 16px; transition: border 0.2s;
        }
        .modal-body input:focus {
            outline: none; border-color: #3498db; box-shadow: 0 0 0 3px rgba(52,152,219,0.15);
        }
        .modal-footer { margin-top: 22px; text-align: right; }
        .modal-footer button {
            padding: 11px 22px; margin-left: 12px; border: none; border-radius: 6px;
            cursor: pointer; font-size: 16px; font-weight: 600; transition: background 0.2s;
        }
        .btn-save { background: #27ae60; color: white; }
        .btn-save:hover { background: #219653; }
        .btn-cancel { background: #95a5a6; color: white; }
        .btn-cancel:hover { background: #7f8c8d; }
        .close {
            position: absolute; top: 14px; right: 18px; font-size: 28px; cursor: pointer;
            color: #aaa; font-weight: bold; transition: color 0.2s;
        }
        .close:hover { color: #e74c3c; }

        /* ТОСТ */
        .toast {
            position: fixed; top: 20px; left: 50%; transform: translateX(-50%);
            z-index: 2000; max-width: 500px; width: 90%;
        }
        .toast-content {
            background: #e74c3c; color: white; padding: 16px 20px;
            border-radius: 10px; box-shadow: 0 8px 25px rgba(231,76,60,0.3);
            display: flex; justify-content: space-between; align-items: center;
            font-size: 16px; font-weight: 500; animation: toastSlide 0.4s ease-out;
        }
        @keyframes toastSlide {
            from { opacity: 0; transform: translateY(-20px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .toast-close {
            cursor: pointer; font-size: 22px; font-weight: bold; margin-left: 15px;
            transition: color 0.2s;
        }
        .toast-close:hover { color: #fff; }
        
                .pagination {
            margin-top: 30px; text-align: center; font-size: 16px;
            display: flex; justify-content: center; align-items: center; gap: 10px; flex-wrap: wrap;
        }
        .pagination a, .pagination span {
            padding: 8px 14px; border-radius: 6px; text-decoration: none; transition: all 0.2s;
        }
        .pagination a {
            background: #3498db; color: white;
        }
        .pagination a:hover { background: #2980b9; }
        .pagination span {
            background: #ecf0f1; color: #95a5a6; cursor: not-allowed;
        }
        .pagination input[type="number"] {
            width: 60px; padding: 6px 8px; font-size: 14px; border: 1px solid #ccc; border-radius: 4px; text-align: center;
        }
        .pagination button {
            padding: 6px 12px; background: #27ae60; color: white; border: none; border-radius: 4px;
            font-size: 14px; cursor: pointer;
        }
        .pagination button:hover { background: #219653; }
    </style>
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

    <h1>Процедуры</h1>

    <!-- ОШИБКА ПРИ ДОБАВЛЕНИИ -->
    <c:if test="${not empty addError}">
        <div class="error">${addError}</div>
    </c:if>

    <!-- ФОРМА ДОБАВЛЕНИЯ -->
    <form method="post" action="procedures" class="add-form">
        <input type="hidden" name="action" value="save">
        <input type="text" name="name" placeholder="Название процедуры" required
               value="${tempAddProcedure != null ? tempAddProcedure.name : ''}">
        <input type="number" name="duration" placeholder="Длительность (мин)" min="1" required
               value="${tempAddProcedure != null ? tempAddProcedure.duration : ''}">
        <input type="number" name="price" step="0.01" placeholder="Цена" min="0" required
               value="${tempAddProcedure != null ? tempAddProcedure.price : ''}">
        <button type="submit">Добавить процедуру</button>
    </form>

    <!-- СПИСОК ПРОЦЕДУР -->
    <table>
        <tr>
            <th>ID</th>
            <th>Название</th>
            <th>Длительность</th>
            <th>Цена</th>
            <th>Действия</th>
        </tr>
        <c:forEach var="p" items="${pagination.items}">
            <tr>
                <td>${p.procedureId}</td>
                <td>${p.name}</td>
                <td>${p.duration} мин</td>
                <td><fmt:formatNumber value="${p.price}" type="currency" currencySymbol="₽"/></td>
                <td class="actions">
                    <a href="#" onclick="openEditModal(${p.procedureId}, '${p.name}', ${p.duration}, ${p.price}); return false;">Изменить</a>
                    <a href="procedures?action=delete&id=${p.procedureId}"
                       onclick="return confirm('Удалить процедуру?');">Удалить</a>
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
        <div class="modal-header">Редактирование процедуры</div>

        <c:if test="${not empty modalError}">
            <p style="color: #c0392b; background: #fdf2f2; padding: 12px; border-radius: 6px; margin: 12px 0; border: 1px solid #f5c6cb;">
                ${modalError}
            </p>
        </c:if>

        <form method="post" action="procedures" id="editForm">
            <input type="hidden" name="action" value="save">
            <input type="hidden" name="id" id="editId" value="${procedure.procedureId}">
            <div class="modal-body">
                <input type="text" name="name" id="editName" placeholder="Название процедуры"
                       value="${procedure.name}" required>
                <input type="number" name="duration" id="editDuration" placeholder="Длительность (мин)"
                       value="${procedure.duration}" min="1" required>
                <input type="number" name="price" id="editPrice" step="0.01" placeholder="Цена"
                       value="${procedure.price}" min="0" required>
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
    function openEditModal(id, name, duration, price) {
        document.getElementById('editId').value = id;
        document.getElementById('editName').value = name;
        document.getElementById('editDuration').value = duration;
        document.getElementById('editPrice').value = price;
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