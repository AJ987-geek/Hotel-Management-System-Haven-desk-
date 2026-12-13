# Hotel Management System

Java console application backed by MySQL.

## Database configuration

Before running the application, configure these environment variables in your shell or IDE run configuration:

- `DB_PASSWORD` (required): MySQL password
- `DB_URL` (optional): defaults to `jdbc:mysql://localhost:3306/hotel`
- `DB_USER` (optional): defaults to `root`

Keep credentials in local environment variables or an ignored `.env` file; do not commit them to GitHub.
