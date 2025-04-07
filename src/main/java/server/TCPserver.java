package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * TCP chat server that manages client connections and the chat room.
 */
public class TCPserver {
    private static final int PORT = 12345;
    private static final int THREAD_POOL_SIZE = 50;
    private static ServerSocket serverSocket;
    private static ExecutorService threadPool;
    private static volatile boolean running = true;

    public static void main(String[] args) {
        ChatRoom chatRoom = new ChatRoom();
        threadPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        // Add shutdown hook for graceful termination
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            stopServer();
        }));

        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Server started on port " + PORT);

            // Main server loop
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected: " + clientSocket.getInetAddress());

                    // Handle client in thread pool
                    ClientHandler handler = new ClientHandler(clientSocket, chatRoom);
                    threadPool.submit(handler);
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Server startup error: " + e.getMessage());
        } finally {
            stopServer();
        }
    }

    /**
     * Stops the server and releases resources
     */
    private static void stopServer() {
        running = false;

        // Close server socket
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing server socket: " + e.getMessage());
            }
        }

        // Shutdown thread pool
        if (threadPool != null && !threadPool.isShutdown()) {
            threadPool.shutdown();
        }

        System.out.println("Server shutdown complete");
    }
}