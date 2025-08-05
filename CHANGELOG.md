# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

> **Note:** This project is a continuation and refactor of the original **Jnet IAM** service (`com.jnet.identity_access`), created by the same author of this current project, starting from version 0.1.0. It inherits core functionalities and has been adapted and enhanced under the Arka brand </br> Origin repository: https://github.com/Dev-Jose7/identity-access-service.

## [0.1.1] - 2025-08-05

### Added
- `User`, `Role`, `Permission`, and `Token` entities for authentication and authorization.
- Authentication endpoints: register, login, logout, token refresh, email verification, and password reset.
- JWT-based authentication with Spring Security.
- Spring Data JPA integration for persistence.
- Email service for verification and password reset.
- Rate limiting using Bucket4j.
- Caching with Caffeine.
- OpenAPI (Swagger) documentation.
- Security configuration for public and protected endpoints.
- Unit and integration test setup.

### Notes
- This is the first release under the Arka brand, continuing from Jnet IAM version 0.1.0.
- The project is under active development.
