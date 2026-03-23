package SmartAttendance.controller;

public interface AttendanceOperations {
    void markAttendance(int studentId);
    double calculatePercentage(int studentId);
}
