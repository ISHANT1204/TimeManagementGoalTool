# Time Management and Goal Setting Tool

A Java Swing desktop application for creating personal goals, setting target hours and deadlines, recording time spent, and reviewing progress. It uses MySQL for persistent storage and JDBC for database access.

> This is a GUI-based Java project. It does not use Servlets. The Review 2 rubric shared with the team contains a “Servlet Implementation” item under Java GUI projects; confirm with the faculty how that item applies to a Swing desktop project. Do not present Swing/JDBC as Servlet implementation.

## Technology

- Java 17 or newer
- Java Swing
- MySQL Server
- JDBC with MySQL Connector/J (managed by Maven)
- Maven project structure

## Features in this version

### User

- Login using an email and password
- Navigate through a sidebar workspace with Dashboard, Goals, Calendar, Reports, and Account sections
- Create, edit, list, and delete personal goals
- Set goal title, description, target hours, deadline, and status
- Record a start and end date/time against a goal
- View recorded time entries
- View goal progress based on recorded hours divided by target hours
- Review saved work sessions in a weekly calendar and in a full time-entry list
- View a Java2D progress chart without an external chart library

### Admin

- Add user accounts with USER or ADMIN role
- View registered accounts
- Delete another account and its related goals/time entries
- Add and remove goal types/tracking metrics
- View basic totals for users, goals, and time entries

### Implementation notes

- The interface uses Java Swing and AWT only; no external UI library is required.
- Dashboard summary cards, goal progress rows, and recent entries are loaded from MySQL.

- New account passwords are stored using PBKDF2-HMAC-SHA256 hashes.
- For compatibility with the earlier classroom database, a legacy plain-text password is upgraded to a hash after a successful login.
- Login and progress loading use `SwingWorker` so the Swing event-dispatch thread is not blocked by those operations.
- Time duration is stored in minutes; goal targets are expressed in hours.
- Goal deletion removes related time entries in a database transaction.

## Project structure

```text
TimeManagementGoalTool_Final/
├── database/
│   └── schema.sql
├── src/main/java/
│   ├── app/Main.java
│   ├── dao/
│   ├── gui/
│   ├── interfaces/
│   ├── model/
│   ├── service/
│   └── util/
├── pom.xml
├── .gitignore
└── README.md
```

## Requirements

1. JDK 17 or newer.
2. MySQL Server running locally.
3. IntelliJ IDEA with Maven support (or Maven installed on the command line).
4. A MySQL user that can create and modify tables in `time_management_db`.

## Database setup

1. Open MySQL Workbench and connect to your local MySQL server.
2. Open `database/schema.sql` and execute it. It creates `time_management_db` and the four tables if they do not already exist.
3. The application checks for missing tables at startup and ensures the Admin and generic User demo accounts plus goal settings exist. On an earlier classroom database, the prior demo-user account is migrated to the generic User account without deleting its existing goals/time records.

Tables:

- `users` — account details and role
- `goals` — user-owned goals, target hours, deadline, and status
- `time_entries` — start time, end time, and duration in minutes for a goal
- `goal_settings` — configurable goal types and tracking metrics

## Database environment variables

The application reads its database settings from environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/time_management_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` | JDBC URL |
| `DB_USER` | `root` | MySQL username |
| `DB_PASSWORD` | empty | MySQL password |

**Do not put your database password in source code or commit it to GitHub.**

### IntelliJ setup

1. Open **Run → Edit Configurations**.
2. Select the application configuration for `app.Main` (create an Application configuration if needed).
3. Set **Main class** to `app.Main`.
4. In **Environment variables**, add `DB_USER=root` and `DB_PASSWORD=your_local_mysql_password`.
5. Save the configuration. The password remains local to your machine; do not screenshot or commit it.

## Run the application in IntelliJ

1. Open this folder in IntelliJ IDEA using **File → Open**.
2. Allow IntelliJ to import/sync the Maven project from `pom.xml` and download the MySQL JDBC dependency.
3. Configure the environment variables above.
4. Run `app.Main`.

### Run from a terminal

From the project root, with Maven installed and the environment variables configured:

```bash
mvn clean compile exec:java
```

## Demo accounts

At first startup, the application ensures these demo accounts exist:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@gmail.com` | `admin123` |
| User | `user@gmail.com` | `user123` |

Change these demo passwords before using the application outside a classroom demonstration. If your existing database already contains these accounts in the earlier plain-text format, the application accepts the original password once and upgrades it to a PBKDF2 hash after successful authentication.

## Notes for review and demonstration

- The app is a Java Swing GUI project; it is not a Servlet/web project.
- The GUI and database operations are intended for a local MySQL instance.
- The project should be compiled and run on the team's target computer before screenshots or final claims are made.
- Check the faculty's interpretation of the Servlet item in the GUI rubric before describing that criterion as satisfied.
