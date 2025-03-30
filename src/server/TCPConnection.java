package server;

import java.io.*;
import java.net.*;

public class TCPConnection extends Connection {
    private Socket socket;
    private InputStream inputStream;
    private OutputStream outputStream;

    public TCPConnection(SocketAddress remoteAddress) {
        super(remoteAddress, ProtocolType.TCP);
    }

    @Override
    public synchronized void connect() throws IOException {
        if (isConnected) return;
        this.socket = new Socket();
        this.socket.connect(remoteAddress);
        this.inputStream = socket.getInputStream();
        this.outputStream = socket.getOutputStream();
        this.isConnected = true;
    }

    @Override
    public synchronized void disconnect() throws IOException {
        if (!isConnected) return;
        try {
            inputStream.close();
            outputStream.close();
            socket.close();
        } finally {
            isConnected = false;
        }
    }

    @Override
    public synchronized void send(byte[] data) throws IOException {
        if (!isConnected) throw new IOException("Not connected");
        outputStream.write(data);
        outputStream.flush();
    }

    @Override
    public synchronized byte[] receive() throws IOException {
        if (!isConnected) throw new IOException("Not connected");
        byte[] buffer = new byte[1024];
        int bytesRead = inputStream.read(buffer);
        if (bytesRead == -1) return null;
        
        byte[] result = new byte[bytesRead];
        System.arraycopy(buffer, 0, result, 0, bytesRead);
        return result;
    }
}