
package main.java.server;

import java.io.IOException;
import java.net.*;
import java.util.Scanner;

public class UDPclient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 9090;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        DatagramSocket socket = new DatagramSocket();
        InetAddress serverInet = InetAddress.getByName(SERVER_ADDRESS);

        // Send username first
        System.out.print("Enter your username: ");
        String username = scanner.nextLine();
        byte[] usernameData = username.getBytes();
        socket.send(new DatagramPacket(usernameData, usernameData.length, serverInet, SERVER_PORT));

        // Thread to listen for messages
        Thread listener = new Thread(() -> {
            byte[] buffer = new byte[BUFFER_SIZE];
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(packet);
                    String msg = new String(packet.getData(), 0, packet.getLength());
                    System.out.println(msg);
                } catch (IOException e) {
                    break;
                }
            }
        });
        listener.setDaemon(true);
        listener.start();

        // Main message sending loop
        while (true) {
            String message = scanner.nextLine();
            if (message.equalsIgnoreCase("exit")) break;
            byte[] data = message.getBytes();
            socket.send(new DatagramPacket(data, data.length, serverInet, SERVER_PORT));
        }

        socket.close();
        System.out.println("Disconnected.");
    }
}
