package SmartAttendance.view;

import SmartAttendance.controller.AttendanceController;
import SmartAttendance.model.Attendance;
import SmartAttendance.model.Student;
import SmartAttendance.network.Client;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;

/**
 * Attendance table and actions.
 */
public class AttendancePanel extends JPanel {
    private final AttendanceController attendanceController;
    private final DefaultTableModel tableModel;
    private final JTable attendanceTable;
    private final Client client = new Client();

    public AttendancePanel(AttendanceController attendanceController) {
        this.attendanceController = attendanceController;
        this.tableModel = new DefaultTableModel(new Object[]{"Attendance ID", "Student ID", "Date", "Status"}, 0);
        this.attendanceTable = new JTable(tableModel);
        initializeUi();
        refreshTable();
    }

    private void initializeUi() {
        setLayout(new BorderLayout());
        add(new JScrollPane(attendanceTable), BorderLayout.CENTER);

        JButton presentButton = new JButton("Mark Present");
        JButton absentButton = new JButton("Mark Absent");
        JButton percentageButton = new JButton("View Percentage");
        JButton shareButton = new JButton("Share Network Report");

        presentButton.addActionListener(e -> markSelected("Present"));
        absentButton.addActionListener(e -> markSelected("Absent"));
        percentageButton.addActionListener(e -> viewPercentage());
        shareButton.addActionListener(e -> shareAttendance());

        JPanel controls = new JPanel();
        controls.add(presentButton);
        controls.add(absentButton);
        controls.add(percentageButton);
        controls.add(shareButton);
        add(controls, BorderLayout.SOUTH);
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Attendance> entries = attendanceController.getAttendanceRecords();
        for (Attendance attendance : entries) {
            tableModel.addRow(new Object[]{attendance.getAttendanceId(), attendance.getStudentId(),
                    attendance.getDate(), attendance.getStatus()});
        }
    }

    private void markSelected(String status) {
        Student student = selectStudent();
        if (student != null) {
            attendanceController.markAttendance(student.getId(), status);
            refreshTable();
            JOptionPane.showMessageDialog(this, status + " marked for " + student.getName());
        }
    }

    private Student selectStudent() {
        List<Student> students = attendanceController.getStudents();
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add students before marking attendance.");
            return null;
        }
        return (Student) JOptionPane.showInputDialog(this, "Select Student", "Student Selection",
                JOptionPane.QUESTION_MESSAGE, null, students.toArray(), students.get(0));
    }

    private void viewPercentage() {
        Student student = selectStudent();
        if (student != null) {
            double percentage = attendanceController.calculatePercentage(student.getId());
            JOptionPane.showMessageDialog(this,
                    student.getName() + " attendance: " + String.format("%.2f", percentage) + "%");
        }
    }

    private void shareAttendance() {
        boolean success = client.sendAttendanceData("localhost", 5050,
                "Attendance entries shared: " + attendanceController.getAttendanceRecords().size());
        JOptionPane.showMessageDialog(this, success ? "Attendance report sent to server." : "Failed to send report.");
    }
}
