# 🎓 Learning Management System (LMS) Portal

Welcome to the **LMS Portal**—a full-stack web application designed to facilitate online learning and course management. It features distinct interfaces and access-controlled dashboards for **Administrators**, **Lecturers**, and **Students**.

---

## 🚀 System Architecture & How It Works

The LMS Portal is built using a modern decoupled architecture:

```mermaid
graph TD
    Client[React Frontend - Vite on :5173] -->|API Requests with JWT| Proxy[Vite Dev Server Proxy]
    Proxy -->|Forward /api| Server[Spring Boot Backend - Java on :8080]
    Server -->|Spring Security & JPA| DB[(MySQL Database - lms_portal on :3306)]
```

### 🔐 Security & Connectivity
1. **JWT-Based Authentication**: Users log in through the frontend, receiving a JSON Web Token (JWT) from the backend. The token is stored in `localStorage` and sent in the `Authorization: Bearer <token>` header for subsequent requests.
2. **Spring Security**: Access-control is strictly enforced on the API endpoints depending on user roles (`ROLE_ADMIN`, `ROLE_LECTURER`, `ROLE_STUDENT`).
3. **Database Connectivity**: The Spring Boot backend connects to a MySQL instance using Spring Data JPA. Database tables are automatically managed and updated via Hibernate's `ddl-auto=update` property.

---

## 🛠️ Technology Stack

### Frontend
* **Core**: React 18, JavaScript
* **Build Tool**: Vite
* **Routing**: React Router DOM (v6)
* **Icons**: React Icons
* **Charts & Analytics**: Recharts (used for student performance and resource tracking)

### Backend
* **Language & Framework**: Java 17+, Spring Boot (3.2.4)
* **Security**: Spring Security, JWT (Java JWT - io.jsonwebtoken)
* **Data Access**: Spring Data JPA, Hibernate
* **Database**: MySQL Driver (mysql-connector-j)

---

## 🗄️ Database Schema & Models

The system consists of the following key entities:
* **User**: Handles authentication and user profiles (`ADMIN`, `LECTURER`, or `STUDENT`).
* **Subject**: The courses created in the platform. Each subject is taught by a `LECTURER`.
* **Enrollment**: Many-to-many relationship mapping `STUDENTS` to their enrolled `SUBJECTS`.
* **Video**: Video lectures uploaded under a subject.
* **StudyMaterial**: Auxiliary documents and reading materials for a subject.
* **UserProgress**: Tracks which `VIDEOS` a `STUDENT` has watched/completed.
* **Quiz**: Assessments created by a `LECTURER` for a specific `SUBJECT`.
* **Question**: Multiple-choice questions (MCQs) belonging to a `QUIZ`.
* **QuizSubmission**: Records of `STUDENT` quiz attempts, capturing answers, timestamps, and scores.

---

## 🔌 API Endpoints Summary

### 🔑 Authentication
* `POST /api/auth/signin`: Authenticate user & return JWT token.
* `POST /api/auth/signup`: Register a new user.
* `GET /api/auth/me`: Retrieve current authenticated user details.

### 📚 Subjects / Courses
* `GET /api/subjects`: Get all subjects.
* `POST /api/subjects`: Create a new subject (Admin/Lecturer).
* `PUT /api/subjects/{id}`: Update subject details.
* `DELETE /api/subjects/{id}`: Remove a subject.
* `POST /api/subjects/{id}/enroll`: Enroll a student.
* `POST /api/subjects/{id}/unenroll`: Unenroll a student.

### 👤 Users
* `GET /api/users/role/{role}`: Fetch users filtered by their role.

### 📁 Course Content & Progress
* `GET /api/content/subjects/{subjectId}/videos`: Get all videos in a subject.
* `POST /api/content/subjects/{subjectId}/videos`: Add a video.
* `DELETE /api/content/videos/{id}`: Delete a video.
* `GET /api/content/subjects/{subjectId}/materials`: Get all PDF/Doc materials in a subject.
* `POST /api/content/subjects/{subjectId}/materials`: Add study material.
* `POST /api/content/progress`: Track/update student video completion progress.

### 📝 Quizzes
* `GET /api/quizzes/subjects/{subjectId}`: Get quizzes for a subject.
* `GET /api/quizzes/{id}`: Get quiz by ID.
* `POST /api/quizzes/subjects/{subjectId}`: Create a quiz.
* `POST /api/quizzes/{quizId}/questions`: Add questions to a quiz.
* `POST /api/quizzes/{quizId}/submit?studentId={studentId}`: Submit answers for grading.
* `GET /api/quizzes/submissions/student/{studentId}/subject/{subjectId}`: Fetch student's grades.

### 📊 Analytics
* `GET /api/analytics/admin`: System-wide statistics for Administrators.
* `GET /api/analytics/lecturer/{lecturerId}`: Enrollment and quiz statistics for Lecturers.
* `GET /api/analytics/student/{studentId}`: Course completion and quiz grade summaries for Students.

---

## ⚙️ How to Setup & Run

### Prerequisites
* **Java**: JDK 17 or higher
* **Node.js**: Node 18+ and `npm`
* **MySQL**: Running local instance on port `3306` with database `lms_portal` (auto-creates if it doesn't exist).

### 1. Database Setup
Ensure MySQL is running. The credentials used by the backend are:
* **Username**: `root`
* **Password**: `root`

> [!NOTE]
> If your MySQL password is different, update the values in `backend/src/main/resources/application.properties`.

### 2. Run Backend
From the root folder, navigate to the `backend` directory and run using the Maven wrapper or tool inside the workspace:
```bash
cd backend
..\.tools\apache-maven-3.9.8\bin\mvn.cmd spring-boot:run
```
The backend server runs on `http://localhost:8080`.

### 3. Run Frontend
From the root folder, navigate to the `frontend` directory:
```bash
cd frontend
npm install
npm run dev
```
The frontend dev server runs on `http://localhost:5173`.

---

## 🔑 Default Test Accounts

On application startup, the database is automatically seeded with the following default accounts for testing:

| Role | Username | Password | Email |
| :--- | :--- | :--- | :--- |
| **System Admin** | `admin` | `admin123` | `admin@lms.com` |
| **Lecturer** | `lecturer` | `lecturer123` | `lecturer@lms.com` |
| **Student** | `student` | `student123` | `student@lms.com` |
