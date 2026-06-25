document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("authSection").classList.remove("hidden");
});

let selectedRoom = null;
let userRole = null;

// ===================== MESSAGE =====================
function showMessage(msg, type = "success") {
    const box = document.getElementById("messageBox");
    box.innerText = msg;
    box.className = type;
    box.classList.remove("hidden");
    setTimeout(() => box.classList.add("hidden"), 3000);
}

// ===================== AUTH =====================
function signup() {
    fetch("http://localhost:8080/signup", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `username=${username.value}&password=${password.value}`
    })
    .then(r => r.text())
    .then(res => {
        if (res === "SIGNED_UP") showMessage("Signup successful");
        else showMessage("User already exists", "error");
    });
}

function login() {
    fetch("http://localhost:8080/login", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `username=${username.value}&password=${password.value}`
    })
    .then(r => r.text())
    .then(res => {
        if (res.startsWith("LOGIN_")) {
            userRole = res.replace("LOGIN_", "").toLowerCase();
            authSection.classList.add("hidden");
            roomsSection.classList.remove("hidden");
            if (userRole === "admin") adminPanel.classList.remove("hidden");
            loadRooms();
            showMessage("Logged in as " + userRole);
        } else {
            showMessage("Invalid login", "error");
        }
    });
}

// ===================== LOAD ROOMS =====================
function loadRooms() {
    fetch("http://localhost:8080/rooms")
        .then(r => r.json())
        .then(data => {
            roomsTableBody.innerHTML = "";

            data.forEach(room => {
                const booked = room.booked === true;
                let actionBtn = "";

                if (userRole === "admin") {
                    // ADMIN: can delete rooms
                    actionBtn = `
                        <button class="btn-booked"
                            onclick="deleteRoom('${room.room_number}')">
                            Delete
                        </button>
                    `;
                } else {
                    // USER: can ONLY book (cannot cancel)
                    actionBtn = `
                        <button class="${booked ? "btn-booked" : "btn-book"}"
                            ${booked ? "disabled" : `onclick="openModal('${room.room_number}')"`}>
                            ${booked ? "Booked" : "Book"}
                        </button>
                    `;
                }

                roomsTableBody.innerHTML += `
                    <tr>
                        <td>${room.room_number}</td>
                        <td>${room.room_type}</td>
                        <td>${room.price}</td>
                        <td>${booked ? "Booked" : "Available"}</td>
                        <td>${actionBtn}</td>
                    </tr>
                `;
            });
        });
}

// ===================== BOOKING =====================
function openModal(room) {
    selectedRoom = room;
    roomLabel.innerText = room;
    bookingModal.style.display = "block";
}

function closeModal() {
    bookingModal.style.display = "none";
    guestName.value = checkIn.value = checkOut.value = "";
}

function confirmBooking() {
    fetch("http://localhost:8080/book", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body:
            `room_number=${selectedRoom}` +
            `&guest_name=${guestName.value}` +
            `&check_in=${checkIn.value}` +
            `&check_out=${checkOut.value}`
    })
    .then(r => r.text())
    .then(res => {
        if (res === "BOOKED") {
            showMessage("Room booked");
            closeModal();
            loadRooms();
        } else {
            showMessage(res.replaceAll("_", " "), "error");
        }
    });
}

// ===================== ADMIN =====================
function addRoom() {
    fetch("http://localhost:8080/admin/addRoom", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body:
            `room_number=${adminRoomNumber.value}` +
            `&room_type=${adminRoomType.value}` +
            `&price=${adminPrice.value}`
    })
    .then(r => r.text())
    .then(res => {
        if (res === "ROOM_ADDED") {
            showMessage("Room added");
            loadRooms();
        } else {
            showMessage("Failed to add room", "error");
        }
    });
}

function deleteRoom(room) {
    if (!confirm("Delete room " + room + "?")) return;

    fetch("http://localhost:8080/admin/deleteRoom", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `room_number=${room}`
    })
    .then(r => r.text())
    .then(res => {
        if (res === "ROOM_DELETED") {
            showMessage("Room deleted");
            loadRooms();
        } else {
            showMessage("Delete failed", "error");
        }
    });
}

