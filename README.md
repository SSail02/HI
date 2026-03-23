# Smart Attendance Logger Pro

Smart Attendance Logger Pro is a Java Swing desktop microproject that demonstrates MVC architecture, JDBC with MySQL, file handling, networking, multithreading, and professional modular design.

## Project Structure

```
SmartAttendance/
├── controller/
├── database/
├── model/
├── network/
├── sql/
├── util/
├── view/
└── Main.java
```

## Modules

- **Authentication Module**: Register/login using SHA-256 password hashing.
- **Student Management**: Add and view students using `Person`/`Student` inheritance.
- **Attendance Module**: Mark present/absent and calculate percentage through `AttendanceOperations`.
- **File Handling Module**: Backup student and attendance records to CSV/TXT files.
- **Database Module**: Persist users, students, and attendance with JDBC + PreparedStatement.
- **Networking Module**: Share attendance payloads over a socket-based client/server setup.
- **Multithreading & Alerts**: Background thread checks low attendance and shows warnings under 75%.

## How to Run

1. Install JDK 17+ and MySQL.
2. Create the schema using `SmartAttendance/sql/schema.sql`.
3. Add MySQL Connector/J to the classpath.
4. Compile:
   ```bash
   javac -cp .:mysql-connector-j-9.2.0.jar SmartAttendance/Main.java
   ```
5. Run:
   ```bash
   java -cp .:mysql-connector-j-9.2.0.jar SmartAttendance.Main
   ```

> On Windows replace `:` with `;` in the classpath.

## Sample Usage Flow

1. Register a user or login with `admin / admin123`.
2. Add students from the dashboard.
3. Mark daily attendance as present or absent.
4. View attendance percentages and low-attendance alerts.
5. Use **Share Network Report** to send a summary to the local socket server.

## Sample Outputs

- **Login popup**: `Login successful.`
- **Attendance alert**: `Rahul Sharma has low attendance: 62.50%`
- **Server console**: `Received attendance payload: Attendance entries shared: 14`

## Viva-Friendly Design Notes

- Demonstrates **OOP concepts**: abstraction, inheritance, encapsulation, and interfaces.
- Follows **MVC separation** to keep GUI, business logic, and persistence manageable.
- Shows **real-world engineering practices** like hashing, prepared statements, file backups, and thread-based monitoring.
