# Medtrack: Patient and Doctor Visit Tracking System

This is a simple RESTful API for tracking patient and doctor visits. The system allows for creating new visits and retrieving a paginated list of patients with their most recent visits.

## Prerequisites

* **Java 21+**
* **Maven 3+**
* **MySQL 8+**
* **Docker & Docker Compose** (for containerized setup)

## Getting Started

### 1. Local Setup

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/your-username/medtrack.git](https://github.com/your-username/medtrack.git)
    cd medtrack
    ```
2.  **Configure MySQL:**
    * Ensure you have a running MySQL instance.
    * Update the database connection properties in `src/main/resources/application.yml` under the `local` profile to match your credentials.
    * The application will automatically create the tables and seed initial data from `src/main/resources/db/dump.sql` on startup.

3.  **Run the application:**
    ```bash
    mvn spring-boot:run -Dspring-boot.run.profiles=local
    ```
    The application will start on `http://localhost:8080`.

---

### 2. Running the Application with Docker Compose

1.  Navigate to the project's root directory.
2.  Build.
    ```bash
    mvn clean package -DskipTests
    ```
3.  Start the services using Docker Compose:
    ```bash
    docker-compose up --build
    ```
---

## API Endpoints

### 1. Create a Visit

**URL:** `/api/visits`
**Method:** `POST`

**Description:** Creates a new patient visit. The time in the request payload should be in the doctor's timezone. The system will prevent double-booking for the same doctor at overlapping times.

**Request Body:**
```json
{
  "start": "2025-09-18T10:00:00+02:00",
  "end": "2025-09-18T10:30:00+02:00",
  "patientId": 1,
  "doctorId": 1
}
```
**Example Response:**
* 201 Created: Visit successfully created.

* 400 Bad Request: Invalid data (e.g., date format error, time conflict).

* 404 Not Found: Patient or doctor not found.



### 2. Get Patients with Visits

**URL:** `/api/patients`
**Method:** `GET`

**Description:** Retrieves a paginated list of patients with their last visit to each doctor.

**Request Body:**
```json
{
  "start": "2025-09-18T10:00:00+02:00",
  "end": "2025-09-18T10:30:00+02:00",
  "patientId": 1,
  "doctorId": 1
}
```
**Query Parameters:**
* page (optional): Page number (default: 0)..

* size (optional): Number of patients per page (default: 20).

* search (optional): Filter patients by first or last name.
* 
* doctorIds (optional): A comma-separated list of doctor IDs to filter by (e.g., 1,3).

**Example Request:**
```bash
curl "http://localhost:8080/api/patients?page=0&size=5&search=Andriy&doctorIds=1,2"
```

**Example Response:**
```json
{
  "data": [
    {
      "firstName": "Andriy",
      "lastName": "Ivanov",
      "lastVisits": [
        {
          "start": "2025-09-18T10:00:00+03:00",
          "end": "2025-09-18T10:30:00+03:00",
          "doctor": {
            "firstName": "Olena",
            "lastName": "Shevchenko",
            "totalPatients": 3
          }
        },
        {
          "start": "2025-09-18T09:00:00+01:00",
          "end": "2025-09-18T09:30:00+01:00",
          "doctor": {
            "firstName": "Ivan",
            "lastName": "Koval",
            "totalPatients": 2
          }
        }
      ]
    }
  ],
  "count": 1
}
```