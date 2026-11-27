# Campus Maintenance Management System

A Java and MySQL-based application designed to manage campus maintenance complaints, technician assignments, complaint progress, and feedback.

## Project Overview

The Campus Maintenance Management System helps students and faculty report maintenance issues and allows administrators and technicians to manage and resolve complaints efficiently.

## Features

- User authentication and role-based access.
- Student and faculty complaint registration.
- Complaint categorization and priority management.
- Admin complaint management and technician assignment.
- Technician dashboard to view assigned complaints.
- Complaint progress updates.
- Complaint history tracking.
- Feedback and rating management.
- Database-driven complaint records.

## User Roles

| Role | Responsibilities |
|---|---|
| Student | Register and track complaints |
| Faculty | Submit and track complaints |
| Admin | Manage complaints and technicians |
| Technician | View assigned complaints and update progress |

## Technologies Used

- Java
- JDBC
- MySQL
- SQL
- Git and GitHub

## Database Structure

The project uses the following five tables:

1. `users` – Stores user account information and roles.
2. `technicians` – Stores technician details and availability.
3. `complaints` – Stores maintenance complaints and their statuses.
4. `feedback` – Stores complaint ratings and comments.
5. `complaint_history` – Tracks complaint status changes.

The database schema is available in `database/schema.sql`.

## Installation and Setup

### Requirements

- Java JDK 21 or compatible version
- MySQL Server
- MySQL Connector/J
- Git (optional)

### Step 1: Clone the repository

```bash
git clone https://github.com/YOUR-GITHUB-USERNAME/Campus-Maintenance-Management-System.git
```

### Step 2: Create the database

Run the SQL file:

```sql
SOURCE database/schema.sql;
```

### Step 3: Configure database credentials

Set these environment variables before running the application.

Windows CMD:

```cmd
set DB_USER=root
set DB_PASSWORD=YOUR_MYSQL_PASSWORD
```

### Step 4: Configure MySQL Connector/J

Place the MySQL Connector/J JAR in the `lib` directory.

### Step 5: Compile and run

Compile the Java source files using your Java IDE or compiler, with the MySQL Connector/J JAR included in the classpath.

Run the main application class after compilation.

## Project Structure

```text
Campus-Maintenance-Management-System/
│
├── database/
│   └── schema.sql
│
├── src/
│   ├── database/
│   ├── dao/
│   └── other Java source files
│
├── lib/
│   └── MySQL Connector/J
│
├── .gitignore
└── README.md
```

## Security

- Database credentials are read through environment variables.
- Passwords and private configuration files should not be committed to GitHub.
- Do not upload real user passwords or sensitive database information.

## Future Enhancements

- Email notifications for complaint updates.
- Dashboard analytics and visual reports.
- Improved complaint tracking.
- Web-based interface.

## Author

B.Tech Computer Science and Engineering (Data Science) Student

**Project:** Campus Maintenance Management System

