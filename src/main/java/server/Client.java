package server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Scanner;

public class Client {
    private static String username;
    private static Connection connection;
    private static final int TCP_PORT = 8080;

    public static void main(String[] args) {
        System.out.println("Starting TCP chat client...");

        // Get username from user
        username = getUsername();
        System.out.println("Welcome, " + username + "!");

        NetworkManager manager = new NetworkManager();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                System.out.println("\nShutting down gracefully...");
                manager.shutdown();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }));

        try (Scanner scanner = new Scanner(System.in)) {
            // Create TCP connection
            connection = setupConnection(manager);

            if (connection == null) {
                System.err.println("Failed to establish connection. Exiting...");
                return;
            }

            System.out.println("\nConnected to server. Start sending messages!");
            System.out.println("Type 'exit' to quit.\n");

            // Message loop
            while (true) {
                System.out.print("Enter message: ");
                String message = scanner.nextLine().trim();

                if (message.equalsIgnoreCase("exit")) {
                    System.out.println("Exiting...");
                    break;
                }

                if (!message.isEmpty()) {
                    sendMessage(manager, connection, message);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                manager.shutdown();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static String getUsername() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Enter your username: ");
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Username cannot be empty. Please try again.");
        }
    }

    private static Connection setupConnection(NetworkManager manager) {
        try {
            InetSocketAddress address = new InetSocketAddress("localhost", TCP_PORT);
            Connection conn = manager.createConnection(address);

            System.out.println("Attempting TCP connection...");
            manager.establishConnection(conn);
            System.out.println("TCP connection established!");

            // Set up receiver
            manager.receiveAsync(conn, data -> {
                System.out.println("\nServer: " + new String(data).trim());
                System.out.print("Enter message: ");
            });

            return conn;
        } catch (Exception e) {
            System.err.println("TCP Error: " + e.getMessage());
            return null;
        }
    }

    private static void sendMessage(NetworkManager manager, Connection connection, String message) {
        try {
            String formattedMessage = String.format("[%s]: %s\n", username, message);
            manager.sendAsync(connection, formattedMessage.getBytes());
            System.out.println("Message sent!");
        } catch (Exception e) {
            System.err.println("Error sending message: " + e.getMessage());
        }
    }
}