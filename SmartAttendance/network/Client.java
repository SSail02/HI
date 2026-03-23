package SmartAttendance.network;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Socket client for sharing attendance data with another node.
 */
public class Client {
    public boolean sendAttendanceData(String host, int port, String payload) {
        try (Socket socket = new Socket(host, port);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
            writer.println(payload);
            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
