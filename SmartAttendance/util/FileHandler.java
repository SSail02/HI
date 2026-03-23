package SmartAttendance.util;

import SmartAttendance.model.Attendance;
import SmartAttendance.model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles CSV-based persistence for offline backups.
 */
public class FileHandler {
    private final Path attendanceFile = Paths.get("attendance_records.csv");
    private final Path studentFile = Paths.get("students.txt");

    public synchronized void saveAttendance(List<Attendance> attendanceList) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(attendanceFile,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("attendance_id,student_id,date,status");
            writer.newLine();
            for (Attendance attendance : attendanceList) {
                writer.write(attendance.getAttendanceId() + "," + attendance.getStudentId() + ","
                        + attendance.getDate() + "," + attendance.getStatus());
                writer.newLine();
            }
        }
    }

    public synchronized List<Attendance> loadAttendance() throws IOException {
        List<Attendance> records = new ArrayList<>();
        if (!Files.exists(attendanceFile)) {
            return records;
        }
        try (BufferedReader reader = Files.newBufferedReader(attendanceFile)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    records.add(new Attendance(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                            LocalDate.parse(parts[2]), parts[3]));
                }
            }
        }
        return records;
    }

    public synchronized void saveStudents(List<Student> students) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(studentFile,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Student student : students) {
                writer.write(student.getId() + "|" + student.getName() + "|" + student.getEmail() + "|"
                        + student.getCourse() + "|" + student.getDepartment());
                writer.newLine();
            }
        }
    }
}
