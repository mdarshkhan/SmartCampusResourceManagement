SmartCampusResourceManagement
============================

SmartCampusResourceManagement is a JavaFX 25.0.1 desktop application that helps university staff manage shared campus resources. It provides:

- Login screen with role-based routing (Admin vs Student)
- Admin dashboard with CRUD management for resources
- Student dashboard to view availability and request bookings
- MySQL-backed persistence using prepared statements

Project Layout
--------------

```
SmartCampusResourceManagement/
├── schema.sql
├── src/
│   └── main/
│       ├── java/
│       │   ├── module-info.java
│       │   └── com/smartcampus/
│       │       ├── MainApp.java
│       │       ├── Launcher.java
│       │       ├── db/DBConnection.java
│       │       ├── models/...
│       │       ├── services/...
│       │       ├── ui/...
│       │       └── util/...
│       └── resources/
│           └── com/smartcampus/views/
│               ├── login.fxml
│               ├── admin_dashboard.fxml
│               └── student_dashboard.fxml
```

Prerequisites
-------------

- Java Development Kit (JDK) 25
- JavaFX SDK 25.0.1 (download from [https://gluonhq.com/products/javafx/](https://gluonhq.com/products/javafx/))
- MySQL Server 8.0 or newer

Database Setup
--------------

1. Create the schema and seed data:

   ```sql
   SOURCE schema.sql;
   ```

2. Update `src/main/java/com/smartcampus/db/DBConnection.java` with your MySQL credentials.

   Default admin credentials created by `schema.sql`:

   - Username: `admin`
   - Password: `admin123`

Build & Run
-----------

1. Define `PATH_TO_FX` to point at the JavaFX SDK `lib` directory:

   **PowerShell (Windows):**

   ```powershell
   $env:PATH_TO_FX = "C:\javafx-sdk-25.0.1\lib"
   ```

   **macOS / Linux (bash):**

   ```bash
   export PATH_TO_FX=/opt/javafx-sdk-25.0.1/lib
   ```

2. Compile the project (create output directory first if desired):

   **PowerShell (Windows):**

   ```powershell
    New-Item -ItemType Directory -Force -Path out | Out-Null
    Get-ChildItem -Recurse src\main\java -Filter *.java |
      ForEach-Object { $_.FullName } | Set-Content sources.txt
    javac --module-path "$env:PATH_TO_FX" --add-modules javafx.controls,javafx.fxml `
      -d out @sources.txt
   ```

   **macOS / Linux (bash):**

   ```bash
   mkdir -p out
   find src/main/java -name "*.java" > sources.txt
   javac --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml \
     -d out @sources.txt
   ```

3. Run the application:

   **PowerShell (Windows):**

   ```powershell
   java --module-path "$env:PATH_TO_FX;out" --add-modules javafx.controls,javafx.fxml `
     -m SmartCampusResourceManagement/com.smartcampus.Launcher
   ```

   **macOS / Linux (bash):**

   ```bash
   java --module-path "$PATH_TO_FX:out" --add-modules javafx.controls,javafx.fxml \
     -m SmartCampusResourceManagement/com.smartcampus.Launcher
   ```

Notes
-----

- Ensure the MySQL JDBC driver (`mysql-connector-j`) is on the runtime classpath when deploying. For local testing, place `mysql-connector-j-<version>.jar` inside a `lib/` directory and add it to the `--class-path` argument as needed.
- All database operations use prepared statements for safety and reliability.
- `SessionManager` keeps track of the authenticated user to support role-based flows.

Happy hacking!

