# Task Management System

A backend-driven **Task Management System** built with **Spring Boot**, **Spring Security**, **Spring Data JPA**, **PostgreSQL**, **Liquibase**, and **Swagger/OpenAPI**.

This project was developed as a university project and demonstrates the implementation of a secure and structured task management platform with support for users, roles, projects, tasks, comments, and password reset functionality.

---

# Student Information

- **First Name:** Mojgan
- **Last Name:** Rezaei
- **Student ID (Matrikelnummer):** 202421264
- **Informatik – Intelligente Systeme (Master)

---
---

## 🔗 Project Repositories
To run the complete full-stack application, both the frontend and backend must be deployed. Use the links below to navigate between the decoupled repositories:
*   **Backend Repository (This Repo):** [https://github.com/mojganrerezaei/taskflow-backend](https://github.com/mojganrerezaei/taskflow-backend)
*   **Frontend Repository (Next.js):** [https://github.com/mojganrerezaei/taskflow-frontend](https://github.com/mojganrerezaei/taskflow-frontend)

---

## 🛠️ Tech Stack & Key Architecture
*   **Framework:** Spring Boot 3.x (Java 17)
*   **Database:** PostgreSQL 17 (with Liquibase for schema migration)
*   **Security:** Spring Security & Stateless JWT Authentication (Access & Refresh Tokens)
*   **ORM / JPA:** Hibernate / Spring Data JPA
*   **API Documentation:** Springdoc OpenAPI / Swagger UI
*   **Database Connection Pooling:** HikariCP

---

# Project Overview

The **Task Management System** is designed to manage users, projects, tasks, and comments in a structured environment.  
It provides:

- User registration and authentication
- Role-based authorization
- Project management
- Task assignment and status management
- Comment management
- Password reset workflow
- Database versioning with Liquibase
- API documentation and testing with Swagger

The project follows a layered backend architecture and exposes REST APIs for all main business operations.

---

# Main Technologies

## Backend
- **Java 21**
- **Spring Boot**
- **Spring MVC**
- **Spring Security**
- **Spring Data JPA / Hibernate**
- **Jakarta Validation**
- **Lombok**

## Database
- **PostgreSQL**

## Database Migration
- **Liquibase**

## API Documentation / Testing
- **Swagger / OpenAPI (springdoc-openapi)**

## Build Tool
- **Maven**

---

# System Features

## Authentication & Security
- User registration
- User login
- Session-based authentication
- Spring Security form login
- Logout support
- Password change
- Forgot password / reset password flow
- Role-based authorization

## User Management
- Create user
- Update user
- Delete user
- Get user by ID
- Get all users
- Enable / disable user account

## Project Management
- Create project
- Update project
- Delete project
- Get project by ID
- Get all projects
- Get projects by owner

## Task Management
- Create task
- Update task
- Delete task
- Get task by ID
- Get tasks by project
- Get tasks by assigned user
- Get tasks by status
- Change task status
- Assign task to user

## Comment Management
- Create comment
- Update comment
- Delete comment
- Get comment by ID
- Get comments by task

## Password Reset
- Generate password reset token
- Reset password using token

---

# Security Model

The application uses:

- **Spring Security**
- **Form Login**
- **HTTP Session / JSESSIONID**

Authentication and session handling are based on **Spring Security + Form Login + Session ID** rather than JWT.

## Roles
The system supports role-based access with at least the following roles:

- `ADMIN`
- `USER`

---

# Architecture

The project follows a layered architecture:

```
Controller
↓
Request DTO
↓
Mapper.toEntity()
↓
Service
↓
Repository
↓
Entity
↓
Mapper.toResponse()
↓
Response DTO
↓
ApiResponse<T>
```

## Database ER Diagram
<p align="center">
  <img src="images/task.pgerd.png" alt="Task Management ERD" width="900"/>
</p>



# Layers

```
1. Controller Layer

Responsible for exposing REST endpoints and receiving HTTP requests.

2. DTO Layer

Used to separate API contracts from persistence entities.

Request DTOs → input from client
Response DTOs → output to client
3. Service Layer

Contains the business logic of the application.

4. Repository Layer

Handles database access through Spring Data JPA repositories.

5. Entity Layer

Represents the database model and table mappings.

6. Mapper Layer

Converts between Entity and DTO objects.

7. Standard API Response Layer
```

# All API responses are wrapped using a generic response model:

ApiResponse<T>

This ensures a consistent API response format.

Standard API Response Format

All REST endpoints return a standardized response structure:
```
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {}
}
```
Example:
```
{
  "success": true,
  "message": "Project created successfully",
  "data": {
    "id": 1,
    "name": "Backend Project"
  }
}
```
# Domain Model

The system includes the following main entities:
```
Role
User
Project
Task
Comment
PasswordResetToken
```

# Entity Relationships

```
Role → User
One role can belong to many users
Role (1) -> (N) User
User → Project
One user can own many projects
User (1) -> (N) Project
Project → Task
One project can contain many tasks
Project (1) -> (N) Task
User → Task
A task can optionally be assigned to a user
User (1) -> (N) Task
Task → Comment
One task can have many comments
Task (1) -> (N) Comment
User → Comment
One user can create many comments
User (1) -> (N) Comment
User → PasswordResetToken
One user can have password reset tokens
User (1) -> (N) PasswordResetToken
Database Design Notes
```
The project database is managed with Liquibase and contains 
versioned migration files for all main tables.

# Main Tables
```
roles
users
projects
tasks
comments
password_reset_tokens
```


# Liquibase also manages:
```
databasechangelog
databasechangeloglock
Liquibase
```
Liquibase is used to version and manage all database schema changes.

Example migration files
```
001-create-role-table.xml
002-create-user-table.xml
003-create-project-table.xml
004-create-task-table.xml
005-create-comment-table.xml
006-create-password-reset-token-table.xml
```
Master changelog
```
db.changelog-master.xml
```

This allows the database schema to be recreated consistently across environments.

Audit / Base Entity / Versioning

The project uses common base fields such as:
```
id
createdAt
updatedAt
version
```
The version field is used for optimistic locking support to reduce the risk of overwriting concurrent updates.

# Conclusion

This project demonstrates the implementation of a structured Task Management System backend with:
```
secure authentication
role-based architecture
layered Spring Boot design
DTO-based REST APIs
PostgreSQL persistence
Liquibase database versioning
Swagger-based API documentation and testing
```
It provides a solid backend foundation for a complete task management application and can be extended further with a full frontend and additional enterprise features.
