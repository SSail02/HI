package SmartAttendance.controller;

import SmartAttendance.database.DBConnection;
import SmartAttendance.model.Attendance;
import SmartAttendance.model.Student;
import SmartAttendance.util.FileHandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Main business controller for student and attendance workflows.
 */
public class AttendanceController implements AttendanceOperations {
    private final List<Student> students = new ArrayList<>();
    private final List<Attendance> attendanceRecords = new ArrayList<>();
    private final FileHandler fileHandler = new FileHandler();

    public AttendanceController() {
        try {
            attendanceRecords.addAll(fileHandler.loadAttendance());
        } catch (IOException ex) {
            System.err.println("Unable to load local attendance backup: " + ex.getMessage());
        }
        loadStudentsFromDatabase();
        loadAttendanceFromDatabase();
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students(name, email, course, department) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getCourse());
            statement.setString(4, student.getDepartment());
            if (statement.executeUpdate() > 0) {
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        student.setId(keys.getInt(1));
                    }
                }
                students.add(student);
                fileHandler.saveStudents(students);
                return true;
            }
        } catch (SQLException | IOException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public List<Attendance> getAttendanceRecords() {
        return new ArrayList<>(attendanceRecords);
    }

    @Override
    public void markAttendance(int studentId) {
        saveAttendance(studentId, "Present");
    }

    public void markAttendance(int studentId, String status) {
        saveAttendance(studentId, status);
    }

    private void saveAttendance(int studentId, String status) {
        String sql = "INSERT INTO attendance(student_id, attendance_date, status) VALUES (?, ?, ?)";
        Attendance attendance = new Attendance(0, studentId, LocalDate.now(), status);
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, studentId);
            statement.setDate(2, Date.valueOf(attendance.getDate()));
            statement.setString(3, status);
            if (statement.executeUpdate() > 0) {
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        attendance.setAttendanceId(keys.getInt(1));
                    }
                }
                attendanceRecords.add(attendance);
                fileHandler.saveAttendance(attendanceRecords);
            }
        } catch (SQLException | IOException ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public double calculatePercentage(int studentId) {
        long total = attendanceRecords.stream().filter(a -> a.getStudentId() == studentId).count();
        long present = attendanceRecords.stream()
                .filter(a -> a.getStudentId() == studentId && "Present".equalsIgnoreCase(a.getStatus()))
                .count();
        return total == 0 ? 0.0 : (present * 100.0) / total;
    }

    public synchronized void autoSaveToFile() {
        try {
            fileHandler.saveAttendance(attendanceRecords);
            fileHandler.saveStudents(students);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void loadStudentsFromDatabase() {
        String sql = "SELECT id, name, email, course, department FROM students";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            students.clear();
            while (resultSet.next()) {
                students.add(new Student(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getString("course"),
                        resultSet.getString("department")));
            }
        } catch (SQLException ex) {
            System.err.println("Student preload skipped: " + ex.getMessage());
        }
    }

    private void loadAttendanceFromDatabase() {
        String sql = "SELECT id, student_id, attendance_date, status FROM attendance";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            attendanceRecords.clear();
            while (resultSet.next()) {
                attendanceRecords.add(new Attendance(
                        resultSet.getInt("id"),
                        resultSet.getInt("student_id"),
                        resultSet.getDate("attendance_date").toLocalDate(),
                        resultSet.getString("status")));
            }
        } catch (SQLException ex) {
            System.err.println("Attendance preload skipped: " + ex.getMessage());
        }
    }
}
