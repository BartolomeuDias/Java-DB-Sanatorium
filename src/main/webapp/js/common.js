function openEditModal() {
    document.getElementById('editModal').style.display = 'flex';
}

function closeEditModal() {
    document.getElementById('editModal').style.display = 'none';
}

window.onclick = function(event) {
    const modal = document.getElementById('editModal');
    if (event.target === modal) {
        closeEditModal();
    }
};

function showToast(message) {
    const toast = document.getElementById('toast');
    const msg = document.getElementById('toastMessage');
    msg.textContent = message;
    toast.style.display = 'block';
    setTimeout(() => {
        if (toast.style.display === 'block') closeToast();
    }, 4000);
}

function closeToast() {
    document.getElementById('toast').style.display = 'none';
}