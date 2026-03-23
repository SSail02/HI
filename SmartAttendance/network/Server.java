package SmartAttendance.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Socket server that receives attendance payloads.
 */
public class Server {
    public void startServer(int port) {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                System.out.println("Attendance server started on port " + port);
                while (true) {
                    try (Socket socket = serverSocket.accept();
                         BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            System.out.println("Received attendance payload: " + line);
                        }
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }, "AttendanceServerThread").start();
    }
}
