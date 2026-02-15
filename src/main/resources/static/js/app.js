// API Base URL
const API_BASE_URL = '/api';

// Tab Navigation
function showTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });

    // Deactivate all nav buttons
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.remove('active');
    });

    // Show selected tab
    document.getElementById(tabName).classList.add('active');

    // Activate selected button
    event.target.classList.add('active');

    // Load content for the tab
    if (tabName === 'rooms') {
        loadAllRooms();
    } else if (tabName === 'reservations') {
        loadAllReservations();
    } else if (tabName === 'booking') {
        loadRoomsForBooking();
    }
}

// ==================== ROOMS ====================

function toggleAddRoom() {
    const form = document.getElementById('addRoomForm');
    form.style.display = form.style.display === 'none' ? 'block' : 'none';
}

function loadAllRooms() {
    fetch(`${API_BASE_URL}/rooms`)
        .then(response => response.json())
        .then(data => displayRooms(data))
        .catch(error => {
            console.error('Error:', error);
            showAlert('Failed to load rooms', 'error');
        });
}

function loadAvailableRooms() {
    fetch(`${API_BASE_URL}/rooms/available`)
        .then(response => response.json())
        .then(data => displayRooms(data))
        .catch(error => {
            console.error('Error:', error);
            showAlert('Failed to load available rooms', 'error');
        });
}

function displayRooms(rooms) {
    const roomsList = document.getElementById('roomsList');
    roomsList.innerHTML = '';

    if (rooms.length === 0) {
        roomsList.innerHTML = '<p class="text-center">No rooms found</p>';
        return;
    }

    rooms.forEach(room => {
        const roomCard = document.createElement('div');
        roomCard.className = 'room-card';
        roomCard.innerHTML = `
            <h3>Room ${room.roomNumber}</h3>
            <div class="room-info"><strong>Type:</strong> ${room.roomType}</div>
            <div class="room-info"><strong>Capacity:</strong> ${room.capacity} guests</div>
            <div class="room-price">$${room.pricePerNight.toFixed(2)}/night</div>
            <div class="room-info">${room.description || 'No description'}</div>
            <span class="room-status ${room.available ? 'available' : 'unavailable'}">
                ${room.available ? 'Available' : 'Unavailable'}
            </span>
            <div class="room-actions">
                <button class="btn btn-primary" onclick="viewRoomDetails(${room.id})">Details</button>
                <button class="btn btn-info" onclick="editRoom(${room.id})">Edit</button>
                <button class="btn btn-danger" onclick="deleteRoom(${room.id})">Delete</button>
            </div>
        `;
        roomsList.appendChild(roomCard);
    });
}

function addRoom(event) {
    event.preventDefault();

    const roomData = {
        roomNumber: document.getElementById('roomNumber').value,
        roomType: document.getElementById('roomType').value,
        pricePerNight: parseFloat(document.getElementById('pricePerNight').value),
        capacity: parseInt(document.getElementById('capacity').value),
        description: document.getElementById('description').value,
        available: true
    };

    fetch(`${API_BASE_URL}/rooms`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(roomData)
    })
    .then(response => {
        if (response.ok) {
            showAlert('Room created successfully!', 'success');
            event.target.reset();
            toggleAddRoom();
            loadAllRooms();
        } else {
            throw new Error('Failed to create room');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showAlert('Error creating room', 'error');
    });
}

function deleteRoom(roomId) {
    if (!confirm('Are you sure you want to delete this room?')) return;

    fetch(`${API_BASE_URL}/rooms/${roomId}`, {
        method: 'DELETE'
    })
    .then(response => {
        if (response.ok) {
            showAlert('Room deleted successfully!', 'success');
            loadAllRooms();
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showAlert('Error deleting room', 'error');
    });
}

function viewRoomDetails(roomId) {
    fetch(`${API_BASE_URL}/rooms/${roomId}`)
        .then(response => response.json())
        .then(room => {
            const modal = document.getElementById('roomModal');
            document.getElementById('roomDetails').innerHTML = `
                <h2>Room ${room.roomNumber}</h2>
                <div class="room-info"><strong>Type:</strong> ${room.roomType}</div>
                <div class="room-info"><strong>Capacity:</strong> ${room.capacity} guests</div>
                <div class="room-info"><strong>Price per Night:</strong> $${room.pricePerNight.toFixed(2)}</div>
                <div class="room-info"><strong>Description:</strong> ${room.description || 'N/A'}</div>
                <div class="room-info"><strong>Status:</strong> ${room.available ? 'Available' : 'Unavailable'}</div>
            `;
            modal.classList.add('show');
        })
        .catch(error => console.error('Error:', error));
}

function editRoom(roomId) {
    // This would open an edit form - for now, just show alert
    showAlert('Edit functionality coming soon', 'info');
}

// ==================== RESERVATIONS ====================

function loadAllReservations() {
    fetch(`${API_BASE_URL}/reservations`)
        .then(response => response.json())
        .then(data => displayReservations(data))
        .catch(error => {
            console.error('Error:', error);
            showAlert('Failed to load reservations', 'error');
        });
}

function loadReservationsByStatus(status) {
    fetch(`${API_BASE_URL}/reservations/status/${status}`)
        .then(response => response.json())
        .then(data => displayReservations(data))
        .catch(error => {
            console.error('Error:', error);
            showAlert('Failed to load reservations', 'error');
        });
}

function displayReservations(reservations) {
    const reservationsList = document.getElementById('reservationsList');
    reservationsList.innerHTML = '';

    if (reservations.length === 0) {
        reservationsList.innerHTML = '<p class="text-center">No reservations found</p>';
        return;
    }

    reservations.forEach(reservation => {
        const statusClass = reservation.status.toLowerCase().replace('_', '-');
        const checkInDate = new Date(reservation.checkInDate);
        const checkOutDate = new Date(reservation.checkOutDate);

        const reservationItem = document.createElement('div');
        reservationItem.className = 'reservation-item';
        reservationItem.innerHTML = `
            <div class="reservation-header">
                <h3>${reservation.guestName} - Room #${reservation.roomId}</h3>
                <span class="reservation-status ${statusClass}">${reservation.status}</span>
            </div>
            <div class="reservation-info">
                <div><strong>Email:</strong> ${reservation.guestEmail}</div>
                <div><strong>Phone:</strong> ${reservation.guestPhone}</div>
                <div><strong>Guests:</strong> ${reservation.numberOfGuests}</div>
                <div><strong>Check-in:</strong> ${checkInDate.toLocaleDateString()}</div>
                <div><strong>Check-out:</strong> ${checkOutDate.toLocaleDateString()}</div>
                <div><strong>Total:</strong> $${reservation.totalPrice.toFixed(2)}</div>
            </div>
            <div class="room-actions mt-20">
                <button class="btn btn-primary" onclick="viewReservationDetails(${reservation.id})">Details</button>
                <button class="btn btn-warning" onclick="updateReservationStatus(${reservation.id})">Update Status</button>
                <button class="btn btn-danger" onclick="cancelReservation(${reservation.id})">Cancel</button>
            </div>
        `;
        reservationsList.appendChild(reservationItem);
    });
}

function viewReservationDetails(reservationId) {
    fetch(`${API_BASE_URL}/reservations/${reservationId}`)
        .then(response => response.json())
        .then(reservation => {
            const modal = document.getElementById('reservationModal');
            const checkInDate = new Date(reservation.checkInDate);
            const checkOutDate = new Date(reservation.checkOutDate);

            document.getElementById('reservationDetails').innerHTML = `
                <h2>Reservation #${reservation.id}</h2>
                <div class="reservation-info" style="display: block;">
                    <p><strong>Guest Name:</strong> ${reservation.guestName}</p>
                    <p><strong>Email:</strong> ${reservation.guestEmail}</p>
                    <p><strong>Phone:</strong> ${reservation.guestPhone}</p>
                    <p><strong>Number of Guests:</strong> ${reservation.numberOfGuests}</p>
                    <p><strong>Room ID:</strong> ${reservation.roomId}</p>
                    <p><strong>Check-in:</strong> ${checkInDate.toLocaleDateString()}</p>
                    <p><strong>Check-out:</strong> ${checkOutDate.toLocaleDateString()}</p>
                    <p><strong>Total Price:</strong> $${reservation.totalPrice.toFixed(2)}</p>
                    <p><strong>Status:</strong> ${reservation.status}</p>
                    <p><strong>Notes:</strong> ${reservation.notes || 'None'}</p>
                </div>
            `;
            modal.classList.add('show');
        })
        .catch(error => console.error('Error:', error));
}

function cancelReservation(reservationId) {
    if (!confirm('Are you sure you want to cancel this reservation?')) return;

    fetch(`${API_BASE_URL}/reservations/${reservationId}`, {
        method: 'DELETE'
    })
    .then(response => {
        if (response.ok) {
            showAlert('Reservation cancelled successfully!', 'success');
            loadAllReservations();
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showAlert('Error cancelling reservation', 'error');
    });
}

function updateReservationStatus(reservationId) {
    const newStatus = prompt('Enter new status (PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED):');
    if (!newStatus) return;

    fetch(`${API_BASE_URL}/reservations/${reservationId}/status`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ status: newStatus })
    })
    .then(response => {
        if (response.ok) {
            showAlert('Reservation status updated successfully!', 'success');
            loadAllReservations();
        } else {
            throw new Error('Failed to update status');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showAlert('Error updating reservation status', 'error');
    });
}

// ==================== BOOKING ====================

function loadRoomsForBooking() {
    fetch(`${API_BASE_URL}/rooms/available`)
        .then(response => response.json())
        .then(rooms => {
            const roomSelect = document.getElementById('roomSelect');
            roomSelect.innerHTML = '<option value="">-- Select a Room --</option>';
            rooms.forEach(room => {
                const option = document.createElement('option');
                option.value = room.id;
                option.textContent = `Room ${room.roomNumber} - ${room.roomType} ($${room.pricePerNight}/night)`;
                roomSelect.appendChild(option);
            });
        })
        .catch(error => console.error('Error:', error));
}

function createReservation(event) {
    event.preventDefault();

    const reservationData = {
        roomId: parseInt(document.getElementById('roomSelect').value),
        guestName: document.getElementById('guestName').value,
        guestEmail: document.getElementById('guestEmail').value,
        guestPhone: document.getElementById('guestPhone').value,
        checkInDate: document.getElementById('checkInDate').value,
        checkOutDate: document.getElementById('checkOutDate').value,
        numberOfGuests: parseInt(document.getElementById('numberOfGuests').value),
        notes: document.getElementById('reservationNotes').value
    };

    fetch(`${API_BASE_URL}/reservations`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(reservationData)
    })
    .then(response => {
        if (response.ok) {
            showAlert('Reservation created successfully!', 'success');
            event.target.reset();
            loadAllReservations();
        } else {
            return response.text().then(text => {
                throw new Error(text);
            });
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showAlert('Error creating reservation: ' + error.message, 'error');
    });
}

// ==================== UTILITIES ====================

function closeModal() {
    document.getElementById('roomModal').classList.remove('show');
    document.getElementById('reservationModal').classList.remove('show');
}

function showAlert(message, type = 'info') {
    // Create a simple alert at the top of the page
    const alert = document.createElement('div');
    alert.className = `alert alert-${type}`;
    alert.textContent = message;
    alert.style.position = 'fixed';
    alert.style.top = '20px';
    alert.style.right = '20px';
    alert.style.zIndex = '10000';
    alert.style.maxWidth = '400px';
    alert.style.boxShadow = '0 4px 12px rgba(0,0,0,0.15)';

    document.body.appendChild(alert);

    setTimeout(() => {
        alert.remove();
    }, 4000);
}

// Close modal when clicking outside of it
window.onclick = function(event) {
    const roomModal = document.getElementById('roomModal');
    const reservationModal = document.getElementById('reservationModal');

    if (event.target == roomModal) {
        roomModal.classList.remove('show');
    }
    if (event.target == reservationModal) {
        reservationModal.classList.remove('show');
    }
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    loadAllRooms();
});
