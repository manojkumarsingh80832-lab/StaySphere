# StaySphere – Hotel Booking & Reservation Management System

StaySphere is a backend application developed using Java and Spring Boot. It provides a platform for customers to search hotels, check room availability, make bookings, manage payments, and submit reviews.

The application also provides role-based functionality for hotel owners and administrators.

## 🚀 Features

### 1. User Authentication & Authorization
- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based access control.
- Three user roles: CUSTOMER, HOTEL_OWNER, ADMIN.

### 2. Hotel Management
- Add, update, view, and manage hotels.
- Hotel owner authorization.
- Admin hotel management.
- Hotel status management.

### 3. Room Management
- Add and manage hotel rooms.
- Multiple room types.
- Room availability management.
- Optimistic locking for concurrent updates.

### 4. Hotel Search
- Search hotels.
- Search and filter available rooms.
- Check room availability for selected dates.
- Pagination and sorting.

### 5. Booking Management
- Create hotel bookings.
- Manage booking status.
- Prevent overlapping bookings.
- Handle concurrent booking requests using database locking.

### 6. Payment Management
- Payment record management.
- Payment status tracking.
- Booking and payment association.

### 7. Review Management
- Customers can submit hotel reviews.
- View hotel reviews.
- Manage review records.

### 8. Admin Dashboard
- Admin-only APIs.
- User management.
- Hotel management.
- Dashboard statistics.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Programming Language |
| Spring Boot | Backend Framework |
| Spring MVC | REST API Development |
| Spring Data JPA | Database Operations |
| Hibernate | ORM |
| Spring Security | Authentication & Authorization |
| JWT | Token-Based Authentication |
| MySQL | Database |
| Maven | Build Management |
| Lombok | Boilerplate Code Reduction |
| Swagger / OpenAPI | API Documentation |
| Postman | API Testing |
| Git & GitHub | Version Control |

## 🏗️ Project Architecture

The project follows a layered architecture:

- Controller Layer – Handles HTTP requests and responses.
- Service Layer – Contains business logic.
- Repository Layer – Handles database operations.
- Entity Layer – Represents database tables.
- DTO Layer – Transfers data between client and server.
- Security Layer – Handles JWT authentication and authorization.
- Exception Layer – Handles application exceptions.

## ⚙️ Installation & Setup

### Prerequisites

- Java JDK 25
- Maven
- MySQL
- IntelliJ IDEA or another Java IDE
- Postman

### Step 1: Clone Repository

```bash
git clone https://github.com/manojkumarsingh80832-lab/StaySphere.git
```

### Step 2: Create MySQL Database

```sql
CREATE DATABASE staysphere_db;
```

### Step 3: Configure Environment Variables

Configure the following environment variables in your IDE or system:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_generated_base64_secret
```

Do not commit actual credentials or JWT secrets to GitHub.

### Step 4: Run the Application

Open the project in IntelliJ IDEA and run:

`StaySphereApplication.java`

The application runs on:

```text
http://localhost:8080
```

## 📖 API Documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger provides interactive documentation for exploring and testing REST APIs.

## 🔐 Security

- JWT-based authentication.
- BCrypt password hashing.
- Role-based authorization.
- Protected REST endpoints.
- Environment-based secret configuration.

## 🎯 Learning Outcomes

Through this project, I gained practical experience in:

- Building RESTful APIs using Spring Boot.
- Implementing JWT authentication with Spring Security.
- Designing relational databases using MySQL.
- Working with JPA and Hibernate.
- Implementing role-based authorization.
- Handling database transactions and concurrency.
- Testing APIs using Postman and Swagger.
- Managing source code using Git and GitHub.

## 👨‍💻 Developer

**Manoj Kumar Singh**

MCA Final Year Student

GitHub: [manojkumarsingh80832-lab](https://github.com/manojkumarsingh80832-lab)
