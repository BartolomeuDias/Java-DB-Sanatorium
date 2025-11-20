function openEditModalBooking(id, clientId, hotelRoomId, dateIn, dateOut) {
    document.getElementById('editId').value = id;
    document.getElementById('editClientId').value = clientId;
    document.getElementById('editHotelRoomId').value = hotelRoomId;
    document.getElementById('editDateIn').value = dateIn;
    document.getElementById('editDateOut').value = dateOut;
    document.getElementById('editModal').style.display = 'flex';
}

function openEditModalClient(id, fullName, birthDate, phone, email) {
    document.getElementById('editId').value = id;
    document.getElementById('editFullName').value = fullName;
    document.getElementById('editBirthDate').value = birthDate;
    document.getElementById('editPhone').value = phone;
    document.getElementById('editEmail').value = email;
    document.getElementById('editModal').style.display = 'flex';
}

function openEditModalHotelRoom(id, roomNumber, capacity) {
    document.getElementById('editId').value = id;
    document.getElementById('editRoomNumber').value = roomNumber;
    document.getElementById('editCapacity').value = capacity;
    document.getElementById('editModal').style.display = 'flex';
}

function openEditModalProcedure(id, name, duration, price) {
    document.getElementById('editId').value = id;
    document.getElementById('editName').value = name;
    document.getElementById('editDuration').value = duration;
    document.getElementById('editPrice').value = price;
    document.getElementById('editModal').style.display = 'flex';
}

function openEditModalSchedule(id, procedureId, roomId, staffId, bookingId, dateTime) {
    document.getElementById('editId').value = id;
    document.getElementById('editProcedureId').value = procedureId;
    document.getElementById('editRoomProcId').value = roomId;
    document.getElementById('editStaffId').value = staffId;
    document.getElementById('editBookingId').value = bookingId;
    document.getElementById('editDateTime').value = dateTime;
    document.getElementById('editModal').style.display = 'flex';
}

function openEditModalRoomProcedure(id, roomNumber, capacity) {
    document.getElementById('editId').value = id;
    document.getElementById('editRoomNumber').value = roomNumber;
    document.getElementById('editCapacity').value = capacity;
    document.getElementById('editModal').style.display = 'flex';
}

function openEditModalStaff(id, fullName, position, phone) {
    document.getElementById('editId').value = id;
    document.getElementById('editFullName').value = fullName;
    document.getElementById('editPosition').value = position;
    document.getElementById('editPhone').value = phone;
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
}