function goToPage(totalPages, currentPage, pageSize) {
    const input = document.getElementById('pageInput');
    let page = parseInt(input.value, 10);

    if (isNaN(page) || input.value.trim() === '') {
        input.value = '';
        return;
    }

    if (page < 1) page = 1;
    if (page > totalPages) page = totalPages;
    if (page === currentPage) {
        input.value = '';
        return;
    }

    window.location.href = `?page=${page}&size=${pageSize}`;
}

document.addEventListener('DOMContentLoaded', () => {
    const pageInput = document.getElementById('pageInput');
    if (pageInput) {
        pageInput.addEventListener('focus', function() {
            this.value = '';
        });
    }
});