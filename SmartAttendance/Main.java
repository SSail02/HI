package SmartAttendance;

import SmartAttendance.controller.AttendanceController;
import SmartAttendance.controller.AuthController;
import SmartAttendance.network.Server;
import SmartAttendance.view.DashboardFrame;
import SmartAttendance.view.LoginFrame;

import javax.swing.SwingUtilities;

/**
 * Application bootstrap class.
 */
public class Main {
    public static void main(String[] args) {
        Server server = new Server();
        server.startServer(5050);

        AuthController authController = new AuthController();
        AttendanceController attendanceController = new AttendanceController();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(authController, () -> {
                DashboardFrame dashboardFrame = new DashboardFrame(attendanceController);
                dashboardFrame.setVisible(true);
            });
            loginFrame.setVisible(true);
        });

        Runtime.getRuntime().addShutdownHook(new Thread(attendanceController::autoSaveToFile));
    }
}
