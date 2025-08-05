# identity-access-service
# Jnet IAM — Identity and Access Management Microservice

Welcome to **Jnet IAM**, a lightweight, reusable microservice designed to handle user authentication and authorization for modern distributed applications.

Built with **Spring Boot** and **Spring Security**, Jnet IAM provides all the essential features you need to manage users, roles, permissions, and secure token-based access — so you can focus on building your core business logic.

---

## What does Jnet IAM offer?

- **User Management:** Create, update, and manage users effortlessly.
- **Role & Permission Control:** Fine-grained access control with roles and permissions.
- **JWT Authentication:** Secure stateless authentication using JSON Web Tokens.
- **Email Verification:** Keep your users verified and accounts secure.
- **Password Reset:** Safe and easy password recovery workflows.
- **Rate Limiting & Caching:** Protect your service and improve performance using Bucket4j and Caffeine.
- **Comprehensive REST API:** Fully documented with Swagger/OpenAPI for smooth integration.

---

## Authentication Endpoints at a glance

| Endpoint                         | Description                      |
|---------------------------------|---------------------------------|
| `POST /auth/register`            | Register a new user              |
| `POST /auth/login`               | User login, returns JWT token    |
| `POST /auth/logout`              | Logout user                     |
| `POST /auth/refresh`             | Refresh JWT token               |
| `POST /auth/verify-email-verification` | Confirm user email verification  |
| `POST /auth/send-email-verification`    | Request email verification       |
| `POST /auth/send-password-reset`         | Initiate password reset          |
| `POST /auth/confirm-password-reset`      | Confirm and apply new password   |

---

## Tech Stack & Dependencies

This project leverages proven frameworks and libraries to deliver a secure and maintainable solution:

- Spring Boot (Web, Security, Data JPA, Validation, Mail)
- JWT (via com.auth0:java-jwt)
- Caffeine (Caching)
- Bucket4j (Rate limiting)
- Springdoc OpenAPI (API documentation)
- MySQL (Database)
- Lombok (Boilerplate code reduction)

A full list of dependencies is available in the `pom.xml`.

---

## Getting Started

1. **Clone the repository:**

   ```bash
   git clone https://github.com/Dev-Jose7/identity-access-service.git
   cd identity-access-service
