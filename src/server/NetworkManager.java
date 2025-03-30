package server;

import java.io.IOException;
import java.net.SocketAddress;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;

public class NetworkManager {
    private final Set<Connection> activeConnections = ConcurrentHashMap.newKeySet();
    private final ExecutorService connectionPool = Executors.newCachedThreadPool();
    private volatile boolean shuttingDown = false;

    public Connection createConnection(SocketAddress remoteAddress, 
                                     Connection.ProtocolType protocolType) {
        if (shuttingDown) {
            throw new IllegalStateException("Manager is shutting down");
        }
        
        Connection connection = protocolType == Connection.ProtocolType.TCP ?
                new TCPConnection(remoteAddress) : new UDPConnection(remoteAddress);
        activeConnections.add(connection);
        return connection;
    }

    public void establishConnection(Connection connection) throws IOException {
        if (shuttingDown) {
            throw new IllegalStateException("Manager is shutting down");
        }
        connection.connect();
    }

    public void closeConnection(Connection connection) throws IOException {
        if (connection != null) {
            connection.disconnect();
            activeConnections.remove(connection);
        }
    }

    public void sendJsonAsync(Connection connection, Map<String, Object> data) {
        if (shuttingDown) return;
        
        connectionPool.execute(() -> {
            try {
                if (connection.isConnected()) {
                    String json = JsonUtils.toJson(data);
                    connection.send(json.getBytes());
                }
            } catch (IOException e) {
                handleConnectionError(connection, e, "send");
            }
        });
    }

    public void receiveJsonAsync(Connection connection, JsonCallback callback) {
        if (shuttingDown) return;
        
        connectionPool.execute(() -> {
            try {
                if (connection.isConnected()) {
                    byte[] data = connection.receive();
                    if (data != null && data.length > 0) {
                        Map<String, String> jsonData = JsonUtils.fromJson(new String(data));
                        callback.onDataReceived(jsonData);
                    }
                    if (connection.isConnected() && !shuttingDown) {
                        receiveJsonAsync(connection, callback);
                    }
                }
            } catch (Exception e) {
                handleConnectionError(connection, new IOException("JSON receive error", e), "receive");
            }
        });
    }

    private void handleConnectionError(Connection connection, IOException e, String operation) {
        System.err.println("Error during " + operation + ": " + e.getMessage());
        try {
            closeConnection(connection);
        } catch (IOException ex) {
            System.err.println("Error closing connection: " + ex.getMessage());
        }
    }

    public synchronized void shutdown() throws IOException {
        shuttingDown = true;
        connectionPool.shutdown();
        try {
            if (!connectionPool.awaitTermination(2, TimeUnit.SECONDS)) {
                connectionPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            connectionPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        for (Connection conn : activeConnections) {
            try {
                conn.disconnect();
            } catch (IOException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
        activeConnections.clear();
    }

    public interface JsonCallback {
        void onDataReceived(Map<String, String> data);
    }
}