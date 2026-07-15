import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/*
 * ChatServer - listens for one client connection and enables
 * two-way real-time messaging over TCP/IP sockets.
 * All messages (sent and received) are logged with timestamps
 * to chat_log.txt for later reference.
 *
 * Author: Saniya Gharge
 */
public class ChatServer {
    private static final int PORT = 5050;
    private static PrintWriter logWriter;

    public static void main(String[] args) {
        try {
            logWriter = new PrintWriter(new FileWriter("chat_log.txt", true), true);
            log("SERVER", "Server starting on port " + PORT);

            ServerSocket serverSocket = new ServerSocket(PORT);
            System.out.println("Chat server started. Waiting for a client to connect...");

            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected: " + clientSocket.getInetAddress());
            log("SERVER", "Client connected: " + clientSocket.getInetAddress());

            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));

            // Thread to continuously listen for incoming messages
            Thread receiver = new Thread(() -> {
                String message;
                try {
                    while ((message = in.readLine()) != null) {
                        if (message.equalsIgnoreCase("/exit")) {
                            System.out.println("Client disconnected.");
                            log("SERVER", "Client disconnected");
                            break;
                        }
                        System.out.println("Client: " + message);
                        log("CLIENT", message);
                    }
                } catch (IOException e) {
                    System.out.println("Connection closed.");
                }
            });
            receiver.start();

            // Main thread handles sending messages typed by the server user
            String line;
            while ((line = userInput.readLine()) != null) {
                out.println(line);
                log("SERVER", line);
                if (line.equalsIgnoreCase("/exit")) {
                    break;
                }
            }

            clientSocket.close();
            serverSocket.close();
            logWriter.close();

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void log(String sender, String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        logWriter.println("[" + timestamp + "] " + sender + ": " + message);
    }
}
