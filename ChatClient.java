import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/*
 * ChatClient - connects to ChatServer and enables two-way
 * real-time messaging over TCP/IP sockets.
 * All messages are logged with timestamps to chat_log.txt.
 *
 * Author: Saniya Gharge
 */
public class ChatClient {
    private static final String SERVER_ADDRESS = "127.0.0.1";
    private static final int PORT = 5050;
    private static PrintWriter logWriter;

    public static void main(String[] args) {
        try {
            logWriter = new PrintWriter(new FileWriter("chat_log.txt", true), true);

            Socket socket = new Socket(SERVER_ADDRESS, PORT);
            System.out.println("Connected to chat server at " + SERVER_ADDRESS + ":" + PORT);
            log("CLIENT", "Connected to server");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));

            // Thread to continuously listen for incoming messages
            Thread receiver = new Thread(() -> {
                String message;
                try {
                    while ((message = in.readLine()) != null) {
                        if (message.equalsIgnoreCase("/exit")) {
                            System.out.println("Server ended the chat.");
                            log("CLIENT", "Server disconnected");
                            break;
                        }
                        System.out.println("Server: " + message);
                        log("SERVER", message);
                    }
                } catch (IOException e) {
                    System.out.println("Connection closed.");
                }
            });
            receiver.start();

            // Main thread handles sending messages typed by the client user
            String line;
            while ((line = userInput.readLine()) != null) {
                out.println(line);
                log("CLIENT", line);
                if (line.equalsIgnoreCase("/exit")) {
                    break;
                }
            }

            socket.close();
            logWriter.close();

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    private static void log(String sender, String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        logWriter.println("[" + timestamp + "] " + sender + ": " + message);
    }
}
