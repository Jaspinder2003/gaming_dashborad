package server;

import java.io.IOException;
import java.net.SocketAddress;

/**
 * Base class for TCP network connections.
 * Simplified to remove UDP protocol support.
 */
public abstract class Connection {
    protected SocketAddress remoteAddress;
    protected boolean isConnected = false;

    public Connection(SocketAddress remoteAddress) {
        this.remoteAddress = remoteAddress;
    }

    public abstract void connect() throws IOException;
    public abstract void disconnect() throws IOException;
    public abstract void send(byte[] data) throws IOException;
    public abstract byte[] receive() throws IOException;

    public boolean isConnected() {
        return isConnected;
    }

    public SocketAddress getRemoteAddress() {
        return remoteAddress;
    }
}