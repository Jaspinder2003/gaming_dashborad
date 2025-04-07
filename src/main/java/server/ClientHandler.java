package server;

import java.io.*;
import java.net.Socket;

/**
 * Handles individual client connections to the chat server.
 */
public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private User user;
    private ChatRoom chatRoom;
    private boolean running = true;

    /**
     * Creates a new client handler
     *
     * @param socket The client socket
     * @param chatRoom The chat room to connect to
     */
    public ClientHandler(Socket socket, ChatRoom chatRoom) {
        this.socket = socket;
        this.chatRoom = chatRoom;
    }

    @Override
    public void run() {
        try {
            // Initialize streams
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // User authentication
            out.println("Enter your username: ");
            String username = in.readLine();

            if (username == null || username.trim().isEmpty()) {
                out.println("Invalid username. Disconnecting.");
                return;
            }

            // Create user and join chat
            this.user = new User(username.trim(), this);
            chatRoom.join(user);

            // Main message loop
            String messageContent;
            while (running && (messageContent = in.readLine()) != null) {
                if (messageContent.trim().isEmpty()) {
                    continue;
                }

                System.out.println("[RECEIVED from " + user.getUsername() + "] " + messageContent);

                // Check for commands
                if (messageContent.startsWith("/")) {
                    handleCommand(messageContent);
                } else {
                    // Regular message
                    Message message = new Message(messageContent, user);
                    chatRoom.broadcast(message);
                }
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    /**
     * Sends a message to the client
     *
     * @param message The message to send
     */
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    /**
     * Handles client commands
     *
     * @param command The command string
     */
    private void handleCommand(String command) {
        String[] parts = command.split("\\s+", 2);
        String cmd = parts[0].toLowerCase();

        switch (cmd) {
            case "/help":
                sendMessage("[SYSTEM] Available commands: /help, /users, /exit");
                break;
            case "/users":
                sendMessage("[SYSTEM] Users online: " + chatRoom.getUserCount());
                break;
            case "/exit":
                running = false;
                sendMessage("[SYSTEM] Disconnecting...");
                break;
            default:
                sendMessage("[SYSTEM] Unknown command. Type /help for available commands.");
        }
    }

    /**
     * Cleans up resources when the client disconnects
     */
    private void cleanup() {
        try {
            if (user != null) {
                chatRoom.leave(user);
            }
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }
    }
}