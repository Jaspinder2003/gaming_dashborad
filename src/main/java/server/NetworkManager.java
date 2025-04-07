package server;

import java.io.IOException;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.util.*;
import java.util.concurrent.*;

/**
 * Manages network connections and communication.
 * Streamlined to support TCP connections only.
 */
public class NetworkManager {
    private final Set<Connection> activeConnections = ConcurrentHashMap.newKeySet();
    private final ExecutorService connectionPool = Executors.newCachedThreadPool();
    private volatile boolean shuttingDown = false;

    /**
     * Creates a new TCP connection to the specified address
     */
    public Connection createConnection(SocketAddress remoteAddress) {
        if (shuttingDown) {
            throw new IllegalStateException("Manager is shutting down");
        }

        Connection connection = new TCPConnection(remoteAddress);
        activeConnections.add(connection);
        return connection;
    }

    /**
     * Establishes a connection
     */
    public void establishConnection(Connection connection) throws IOException {
        if (shuttingDown) {
            throw new IllegalStateException("Manager is shutting down");
        }
        connection.connect();
    }

    /**
     * Closes a connection and removes it from active connections
     */
    public void closeConnection(Connection connection) throws IOException {
        if (connection != null) {
            connection.disconnect();
            activeConnections.remove(connection);
        }
    }

    /**
     * Sends data asynchronously over the specified connection
     */
    public void sendAsync(Connection connection, byte[] data) {
        if (shuttingDown) return;

        connectionPool.execute(() -> {
            try {
                if (connection.isConnected()) {
                    connection.send(data);
                }
            } catch (IOException e) {
                handleConnectionError(connection, e, "send");
            }
        });
    }

    /**
     * Sets up asynchronous reception of data from the specified connection
     */
    public void receiveAsync(Connection connection, DataCallback callback) {
        if (shuttingDown) return;

        connectionPool.execute(() -> {
            try {
                if (connection.isConnected()) {
                    byte[] data = connection.receive();
                    if (data != null && data.length > 0) {
                        callback.onDataReceived(data);
                    }
                    // Continue receiving if still connected
                    if (connection.isConnected() && !shuttingDown) {
                        receiveAsync(connection, callback);
                    }
                }
            } catch (SocketTimeoutException e) {
                if (connection.isConnected() && !shuttingDown) {
                    receiveAsync(connection, callback);
                }
            } catch (IOException e) {
                handleConnectionError(connection, e, "receive");
            }
        });
    }

    /**
     * Handles connection errors
     */
    private void handleConnectionError(Connection connection, IOException e, String operation) {
        System.err.println("Error during " + operation + ": " + e.getMessage());
        try {
            closeConnection(connection);
        } catch (IOException ex) {
            System.err.println("Error closing connection: " + ex.getMessage());
        }
    }

    /**
     * Shuts down the manager and closes all connections
     */
    public synchronized void shutdown() throws IOException {
        shuttingDown = true;

        // Shutdown thread pool
        connectionPool.shutdown();
        try {
            if (!connectionPool.awaitTermination(2, TimeUnit.SECONDS)) {
                connectionPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            connectionPool.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // Close all connections
        for (Connection connection : activeConnections) {
            try {
                connection.disconnect();
            } catch (IOException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
        activeConnections.clear();
    }

    /**
     * Callback interface for receiving data
     */
    public interface DataCallback {
        void onDataReceived(byte[] data);
    }
}