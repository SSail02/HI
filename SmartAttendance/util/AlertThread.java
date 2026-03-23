package SmartAttendance.util;

import SmartAttendance.controller.AttendanceController;
import SmartAttendance.model.Student;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.List;

/**
 * Background worker that warns when student attendance is low.
 */
public class AlertThread extends Thread {
    private final AttendanceController attendanceController;
    private volatile boolean running = true;

    public AlertThread(AttendanceController attendanceController) {
        this.attendanceController = attendanceController;
        setName("LowAttendanceAlertThread");
        setDaemon(true);
    }

    @Override
    public void run() {
        while (running) {
            try {
                List<Student> students = attendanceController.getStudents();
                for (Student student : students) {
                    double percentage = attendanceController.calculatePercentage(student.getId());
                    if (percentage > 0 && percentage < 75.0) {
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                                student.getName() + " has low attendance: " + String.format("%.2f", percentage) + "%",
                                "Attendance Alert", JOptionPane.WARNING_MESSAGE));
                    }
                }
                Thread.sleep(30000);
            } catch (InterruptedException ex) {
                interrupt();
                running = false;
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public void shutdown() {
        running = false;
        interrupt();
    }
}
