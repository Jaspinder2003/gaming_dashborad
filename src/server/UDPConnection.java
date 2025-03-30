package server;

import java.io.IOException;
import java.net.*;

public class UDPConnection extends Connection {
    private DatagramSocket socket;

    public UDPConnection(SocketAddress remoteAddress) {
        super(remoteAddress, ProtocolType.UDP);
    }

    @Override
    public synchronized void connect() throws IOException {
        if (isConnected) return;
        this.socket = new DatagramSocket();
        this.socket.connect(remoteAddress);
        this.isConnected = true;
    }

    @Override
    public synchronized void disconnect() throws IOException {
        if (!isConnected) return;
        socket.close();
        isConnected = false;
    }

    @Override
    public synchronized void send(byte[] data) throws IOException {
        if (!isConnected) throw new IOException("Not connected");
        DatagramPacket packet = new DatagramPacket(data, data.length);
        socket.send(packet);
    }

    @Override
    public synchronized byte[] receive() throws IOException {
        if (!isConnected) throw new IOException("Not connected");
        byte[] buffer = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);
        return packet.getData();
    }
}