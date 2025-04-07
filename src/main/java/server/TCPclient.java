package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * TCP chat client for connecting to the chat server.
 */
public class TCPclient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 12345;
    private static final AtomicBoolean running = new AtomicBoolean(true);

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to chat server");

            // Listen for incoming messages from the server in a separate thread
            Thread listener = createListenerThread(in);
            listener.start();

            // Add shutdown hook for graceful termination
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                running.set(false);
                System.out.println("Disconnecting from server...");
            }));

            // Main loop to send messages to the server
            System.out.println("Type your messages (type '/exit' to quit):");
            while (running.get()) {
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("/exit")) {
                    running.set(false);
                    break;
                }
                out.println(message);
            }

        } catch (IOException e) {
            System.err.println("Error connecting to server: " + e.getMessage());
        }

        System.out.println("Disconnected from chat server");
    }

    /**
     * Creates a thread for listening to server messages
     *
     * @param in The input reader for server messages
     * @return The listener thread
     */
    private static Thread createListenerThread(BufferedReader in) {
        Thread listener = new Thread(() -> {
            try {
                String message;
                while (running.get() && (message = in.readLine()) != null) {
                    System.out.println(message);
                }
            } catch (IOException e) {
                if (running.get()) {
                    System.err.println("Connection closed: " + e.getMessage());
                }
            }
        });
        listener.setDaemon(true);
        return listener;
    }
}