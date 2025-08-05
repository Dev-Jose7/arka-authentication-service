# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

## [0.1.0] - 2025-08-05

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
- This is an initial development release aimed at covering core IAM functionalities.
- The project is under active development.
