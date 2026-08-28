# Student Study Planner

A full-stack study organization app for managing subjects, study tasks, assignments, exams, schedules, reminders, and progress in one place.

## Problem Statement

Students often keep deadlines, study sessions, and exam preparation in separate places. Student Study Planner provides one personal workspace for planning study time and measuring progress.

## Current Features

- Session-based registration, login, and logout
- BCrypt password hashing
- User-specific subjects, tasks, assignments, exams, and study sessions
- Subject CRUD with planned/completed hours and calculated progress
- Study task CRUD, priorities, statuses, completion, and filters
- Daily and weekly study planner views
- Assignment deadlines and countdowns
- Exam planning and preparation progress
- Dashboard statistics
- Weekly, monthly, and subject-wise progress tracking
- Calendar event feed
- In-app notifications for overdue and upcoming work
- Case-insensitive search across subjects, tasks, assignments, and exams
- Responsive HTML/CSS/JavaScript frontend

## Technology Stack

- Java 17+
- Spring Boot 3.5
- Spring MVC and Spring Security
- Spring Data JPA / Hibernate
- MySQL
- Maven
- HTML5, CSS3, and vanilla JavaScript

## Project Structure

```text
student-study-planner/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/studentstudyplanner/
│       │   ├── configuration/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── repository/
│       │   └── service/
│       └── test/
├── frontend/
│   ├── index.html
│   ├── css/styles.css
│   └── js/app.js
├── database/
├── README.md
└── .gitignore
```

## Architecture

The backend follows a layered architecture:

```text
HTTP Request
    -> Controller
    -> Service
    -> Repository
    -> MySQL database
```

DTOs keep API contracts separate from JPA entities. All domain queries are scoped to the authenticated user.

## Database Schema

Hibernate creates and updates the development schema with `spring.jpa.hibernate.ddl-auto=update`. The main tables are:

- `users`: student account information
- `subjects`: student subjects and study-hour targets
- `study_tasks`: dated study activities
- `assignments`: assignment deadlines and statuses
- `exams`: exam dates, locations, and preparation percentages
- `study_sessions`: logged study time

Relationships use foreign keys from each student-owned table to `users`; subject-related records also reference `subjects`.

## Configuration

Edit `backend/src/main/resources/application.properties`, or set environment variables:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/student_study_planner?createDatabaseIfNotExist=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
```

Required local software:

- JDK 17 or newer
- Maven 3.9 or newer
- MySQL 8 or newer

## Running the Application

Start MySQL, then run the backend:

```powershell
Set-Location backend
mvn spring-boot:run
```

Serve the frontend with VS Code Live Server on port `5500`, or another static HTTP server. Open `frontend/index.html` through that server. The frontend expects the backend at `http://localhost:8080`.

## REST API

Authentication:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/logout`

Subjects:

- `GET /api/subjects?query=java`
- `POST /api/subjects`
- `PUT /api/subjects/{id}`
- `DELETE /api/subjects/{id}`

Tasks:

- `GET /api/tasks?query=trees&priority=HIGH&status=PENDING&taskDate=2026-08-29`
- `POST /api/tasks`
- `PUT /api/tasks/{id}`
- `DELETE /api/tasks/{id}`
- `PATCH /api/tasks/{id}/complete`

Assignments and exams:

- `GET /api/assignments`
- `GET /api/assignments/upcoming`
- `POST /api/assignments`
- `PUT /api/assignments/{id}`
- `DELETE /api/assignments/{id}`
- `GET /api/exams`
- `GET /api/exams/upcoming`
- `POST /api/exams`
- `PUT /api/exams/{id}`
- `DELETE /api/exams/{id}`

Planning and progress:

- `GET /api/planner/daily?date=2026-08-29`
- `GET /api/planner/weekly?date=2026-08-29`
- `GET /api/dashboard`
- `GET /api/progress`
- `GET /api/progress/sessions`
- `POST /api/progress/sessions`
- `GET /api/calendar?startDate=2026-08-01&endDate=2026-08-31`
- `GET /api/notifications`

All non-authentication endpoints require a logged-in session.

## Testing

Run the backend tests with:

```powershell
Set-Location backend
mvn test
```

Tests cover progress calculations, task completion, ownership validation, and assignment countdowns.

## Screenshots

Add application screenshots here after running the frontend:

- Login and registration
- Dashboard
- Study planner
- Progress view

## Future Enhancements

- Complete CRUD screens for every frontend module
- Dedicated calendar and chart components
- Global exception response handling
- Pagination for large task histories
- Email or browser notifications
- Docker Compose for MySQL and the backend
- CI build and test workflow with GitHub Actions

## Author

Built as a portfolio project for demonstrating Java, Spring Boot, REST API, JPA, MySQL, and frontend fundamentals.
