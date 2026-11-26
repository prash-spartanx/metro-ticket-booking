const API_URL = "/api";

// =========================
// LOAD STATIONS
// =========================

async function loadStations() {

    try {

        const response = await fetch(`${API_URL}/stations`);

        if (!response.ok) {
            throw new Error("Failed to load stations");
        }

        const data = await response.json();

        const stations = data.stations;

        const sourceSelect = document.getElementById("source");
        const destinationSelect = document.getElementById("destination");

        Object.entries(stations).forEach(([station, price]) => {

            const sourceOption = document.createElement("option");

            sourceOption.value = station;
            sourceOption.textContent = `${station} - ₹${price}`;

            sourceSelect.appendChild(sourceOption);


            const destinationOption = document.createElement("option");

            destinationOption.value = station;
            destinationOption.textContent = `${station} - ₹${price}`;

            destinationSelect.appendChild(destinationOption);

        });

        // Update fare whenever stations change

        sourceSelect.addEventListener("change", calculateFare);

        destinationSelect.addEventListener("change", calculateFare);

    } catch (error) {

        showMessage(error.message, false);

    }
}


// =========================
// CALCULATE FARE
// =========================

async function calculateFare() {

    const source = document.getElementById("source").value;

    const destination = document.getElementById("destination").value;

    const fareElement = document.getElementById("fare");

    if (!source || !destination) {

        fareElement.textContent = "₹0";

        return;
    }

    if (source === destination) {

        fareElement.textContent = "Invalid journey";

        return;
    }

    try {

        const response = await fetch(`${API_URL}/stations`);

        const data = await response.json();

        const stations = data.stations;

        const sourcePrice = stations[source];

        const destinationPrice = stations[destination];

        const fare = Math.abs(sourcePrice - destinationPrice);

        fareElement.textContent = `₹${fare}`;

    } catch (error) {

        fareElement.textContent = "Unable to calculate";

    }
}


// =========================
// BOOK TICKET
// =========================

async function bookTicket() {

    const source = document.getElementById("source").value;

    const destination = document.getElementById("destination").value;

    if (!source || !destination) {

        showMessage("Please select both stations", false);

        return;
    }

    if (source === destination) {

        showMessage("Source and destination cannot be same", false);

        return;
    }

    const buyButton = document.getElementById("buyButton");

    buyButton.disabled = true;

    buyButton.textContent = "Booking...";

    try {

        const response = await fetch(`${API_URL}/tickets`, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({

                sourceStation: source,

                destinationStation: destination

            })

        });

        const data = await response.json();

        if (!response.ok) {

            throw new Error(data.error || "Ticket booking failed");

        }

        // Display ticket details

        document.getElementById("ticketId").textContent = data.ticketId;

        document.getElementById("ticketFare").textContent = `₹${data.fare}`;

        document.getElementById("journey").textContent =
            `${data.sourceStation} → ${data.destinationStation}`;

        document.getElementById("expiry").textContent =
            new Date(data.expiresAt).toLocaleString();

        // Automatically fill ticket ID for entry/exit

        document.getElementById("validateTicketId").value = data.ticketId;

        showMessage("Ticket booked successfully!", true);

    } catch (error) {

        showMessage(error.message, false);

    } finally {

        buyButton.disabled = false;

        buyButton.textContent = "Buy Ticket";

    }
}


// =========================
// VALIDATE ENTRY
// =========================

async function validateEntry() {

    const ticketId = document.getElementById("validateTicketId").value.trim();

    if (!ticketId) {

        showMessage("Please enter a ticket ID", false);

        return;
    }

    try {

        const response = await fetch(
            `${API_URL}/tickets/${ticketId}/entry`,
            {
                method: "POST"
            }
        );

        const data = await response.text();

        if (!response.ok) {

            throw new Error(data);

        }

        showMessage(data, true);

    } catch (error) {

        showMessage(error.message, false);

    }
}


// =========================
// VALIDATE EXIT
// =========================

async function validateExit() {

    const ticketId = document.getElementById("validateTicketId").value.trim();

    if (!ticketId) {

        showMessage("Please enter a ticket ID", false);

        return;
    }

    try {

        const response = await fetch(
            `${API_URL}/tickets/${ticketId}/exit`,
            {
                method: "POST"
            }
        );

        const data = await response.text();

        if (!response.ok) {

            throw new Error(data);

        }

        showMessage(data, true);

    } catch (error) {

        showMessage(error.message, false);

    }
}


// =========================
// DISPLAY MESSAGE
// =========================

function showMessage(message, success) {

    const messageElement = document.getElementById("message");

    messageElement.textContent = message;

    messageElement.className = success
        ? "message success"
        : "message error";

}


// =========================
// INITIALIZE
// =========================

loadStations();