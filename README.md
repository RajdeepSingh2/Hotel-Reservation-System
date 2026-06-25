# Hotel Reservation System

A full-stack web application for managing hotel room reservations with user authentication, room management, and booking functionality.

## Project Overview

The Hotel Reservation System is a web-based platform that allows users to browse available hotel rooms, make reservations, and manage bookings. Administrators can add and manage room inventory through a dedicated admin panel.

## Features

### User Features

* User signup and login
* Browse available hotel rooms
* Book rooms with check-in and check-out dates
* Real-time room availability updates
* Booking confirmation and validation

### Admin Features

* Secure admin login
* Add new rooms
* Delete existing rooms
* Manage hotel inventory

## Tech Stack

### Backend

* Java
* Java HttpServer
* JDBC
* MySQL

### Frontend

* HTML5
* CSS3
* JavaScript
* Fetch API

### Database

* MySQL 8.0

## Project Structure

```text
HotelReservationSystem/
├── src/
│   ├── HotelServer.java
│   ├── DBTest.java
│   └── AuthUtil.java
├── lib/
│   └── mysql-connector-java-8.0.30.jar
├── index.html
├── styles.css
├── app.js
├── config.properties
├── RUN_BACKEND.txt
├── README.md
└── .gitignore
```

## Installation

### Prerequisites

* Java JDK 8 or later
* MySQL Server
* MySQL JDBC Connector

### Clone Repository

```bash
git clone https://github.com/RajdeepSingh2/Hotel-Reservation-System.git
cd Hotel-Reservation-System
```

### Configure Database

Update `config.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/hotel_db
db.username=YOUR_DB_USERNAME
db.password=YOUR_DB_PASSWORD
OPENAI_API_KEY=YOUR_OPENAI_API_KEY
```

### Compile

```bash
javac -cp ".;lib/mysql-connector-java-8.0.30.jar" -d out src\HotelServer.java
```

### Run

```bash
java -cp ".;lib/mysql-connector-java-8.0.30.jar;out" HotelServer
```

The backend starts at:

```
http://localhost:8080
```

Open `index.html` in your browser.

## Screenshots

You can add screenshots here showing:

* Login page
* Room booking page
* Admin panel

## Future Improvements

* Payment gateway integration
* Email notifications
* Room search and filtering
* Booking history
* User profile management
* Responsive mobile design

## Author

Rajdeep Singh

B.Tech Computer Science & Engineering

SRM Institute of Science and Technology

