package server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Client {
    private static String username;
    private static Connection connection;
    private static NetworkManager manager = new NetworkManager();

    public static void main(String[] args) {
        System.out.println("Starting JSON Client...");
        
        try (Scanner scanner = new Scanner(System.in)) {
            username = getUsername(scanner);
            System.out.println("Welcome, " + username + "!");
            
            while (true) {
                Connection.ProtocolType protocol = getProtocolType(scanner);
                connection = setupConnection(protocol, scanner);
                
                if (connection == null) continue;
                
                if (!runCommunicationLoop(scanner)) {
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
        } finally {
            try {
                manager.shutdown();
            } catch (IOException e) {
                System.err.println("Shutdown error: " + e.getMessage());
            }
        }
    }

    private static String getUsername(Scanner scanner) {
        while (true) {
            System.out.print("Enter username: ");
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("Username cannot be empty!");
        }
    }

    private static Connection.ProtocolType getProtocolType(Scanner scanner) {
        while (true) {
            System.out.println("\nChoose protocol:");
            System.out.println("1. TCP");
            System.out.println("2. UDP");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            
            switch (scanner.nextLine()) {
                case "1": return Connection.ProtocolType.TCP;
                case "2": return Connection.ProtocolType.UDP;
                case "3": System.exit(0);
                default: System.out.println("Invalid choice");
            }
        }
    }

    private static Connection setupConnection(Connection.ProtocolType protocol, Scanner scanner) {
        try {
            int port = protocol == Connection.ProtocolType.TCP ? 8080 : 9090;
            InetSocketAddress address = new InetSocketAddress("localhost", port);
            Connection conn = manager.createConnection(address, protocol);
            
            System.out.println("Connecting via " + protocol + "...");
            manager.establishConnection(conn);
            
            // Setup JSON response handler
            manager.receiveJsonAsync(conn, json -> {
                System.out.println("\n[Server Response]:");
                json.forEach((k,v) -> System.out.println("  " + k + ": " + v));
                showPrompt();
            });
            
            System.out.println("Connected!");
            return conn;
        } catch (Exception e) {
            System.err.println("Connection failed: " + e.getMessage());
            System.out.println("Press enter to try again...");
            scanner.nextLine();
            return null;
        }
    }

    private static boolean runCommunicationLoop(Scanner scanner) {
        while (true) {
            showPrompt();
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    sendJsonMessage(scanner);
                    break;
                case "2":
                    try {
                        connection.disconnect();
                        return true;
                    } catch (IOException e) {
                        System.err.println("Disconnect failed: " + e.getMessage());
                        return false;
                    }
                case "3":
                    return false;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    private static void showPrompt() {
        System.out.println("\n1. Send JSON message");
        System.out.println("2. Change protocol");
        System.out.println("3. Exit");
        System.out.print("Choose: ");
    }

    private static void sendJsonMessage(Scanner scanner) {
        System.out.print("Enter message content: ");
        String message = scanner.nextLine().trim();
        
        if (message.isEmpty()) {
            System.out.println("Message cannot be empty!");
            return;
        }
        
        Map<String, Object> json = new HashMap<>();
        json.put("username", username);
        json.put("message", message);
        json.put("timestamp", System.currentTimeMillis());
        
        manager.sendJsonAsync(connection, json);
        System.out.println("JSON message sent!");
    }
}