package SmartAttendance.view;

import SmartAttendance.controller.AttendanceController;
import SmartAttendance.model.Student;
import SmartAttendance.util.AlertThread;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/**
 * Main dashboard window.
 */
public class DashboardFrame extends JFrame {
    private final AttendanceController attendanceController;
    private final AttendancePanel attendancePanel;
    private final DefaultTableModel studentTableModel;
    private final AlertThread alertThread;

    public DashboardFrame(AttendanceController attendanceController) {
        this.attendanceController = attendanceController;
        this.attendancePanel = new AttendancePanel(attendanceController);
        this.studentTableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Email", "Course", "Department"}, 0);
        this.alertThread = new AlertThread(attendanceController);
        initializeUi();
        refreshStudentTable();
        alertThread.start();
    }

    private void initializeUi() {
        setTitle("Smart Attendance Logger Pro - Dashboard");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Student Management", buildStudentPanel());
        tabs.addTab("Attendance", attendancePanel);

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField courseField = new JTextField();
        JTextField departmentField = new JTextField();
        JButton addButton = new JButton("Add Student");

        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Email"));
        form.add(emailField);
        form.add(new JLabel("Course"));
        form.add(courseField);
        form.add(new JLabel("Department"));
        form.add(departmentField);
        form.add(new JLabel());
        form.add(addButton);

        JTable studentTable = new JTable(studentTableModel);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> {
            Student student = new Student(0, nameField.getText().trim(), emailField.getText().trim(),
                    courseField.getText().trim(), departmentField.getText().trim());
            if (attendanceController.addStudent(student)) {
                refreshStudentTable();
                JOptionPane.showMessageDialog(this, "Student added successfully.");
                nameField.setText("");
                emailField.setText("");
                courseField.setText("");
                departmentField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add student.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (Student student : attendanceController.getStudents()) {
            studentTableModel.addRow(new Object[]{student.getId(), student.getName(), student.getEmail(),
                    student.getCourse(), student.getDepartment()});
        }
        attendancePanel.refreshTable();
        attendanceController.autoSaveToFile();
    }
}
