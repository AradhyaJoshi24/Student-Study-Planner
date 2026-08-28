# Contributing

## Local setup

1. Install JDK 17+, Maven 3.9+, and MySQL 8+.
2. Configure the database using the environment variables in `README.md`.
3. Run the backend tests with `mvn test` from `backend/`.

## Pull requests

- Keep changes focused and beginner-friendly.
- Add or update tests for behavior changes.
- Keep user-owned data scoped to the authenticated user.
- Do not commit passwords, connection strings with credentials, or generated build files.
- Describe the change and how it was verified.
