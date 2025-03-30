package server;

import java.io.*;
import java.net.*;

public class NetworkTestServer {
    private static final int TCP_PORT = 8080;
    private static final int UDP_PORT = 9090;
    
    public static void main(String[] args) throws IOException {
        // Start TCP Server
        new Thread(() -> startTcpServer()).start();
        
        // Start UDP Server
        new Thread(() -> startUdpServer()).start();
        
        System.out.println("JSON Servers started on ports " + TCP_PORT + " (TCP) and " + UDP_PORT + " (UDP)");
    }

    private static void startTcpServer() {
        try (ServerSocket serverSocket = new ServerSocket(TCP_PORT)) {
            System.out.println("TCP JSON Server listening on port " + TCP_PORT);
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleTcpClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.println("TCP Server error: " + e.getMessage());
        }
    }

    private static void startUdpServer() {
        try (DatagramSocket socket = new DatagramSocket(UDP_PORT)) {
            System.out.println("UDP JSON Server listening on port " + UDP_PORT);
            byte[] buffer = new byte[1024];
            
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                new Thread(() -> handleUdpPacket(socket, packet)).start();
            }
        } catch (IOException e) {
            System.err.println("UDP Server error: " + e.getMessage());
        }
    }

    private static void handleTcpClient(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {  // AUTO-FLUSH ENABLED
            
            String input;
            System.out.println((input = in.readLine()));
            while ((input = in.readLine()) != null) {  // ACTUALLY READ INCOMING DATA
                System.out.println("[SERVER] Received: " + input);
                
                // SIMPLE ECHO RESPONSE (MODIFY FOR YOUR GAME LOGIC)
                String response = "{\"status\":\"received\",\"your_message\":" + input + "}";
                out.println(response);  // CRITICAL: println() ADDS NEWLINE FOR READLINE()
                System.out.println("[SERVER] Sent: " + response);
            }
        } catch (IOException e) {
            System.err.println("TCP Error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Socket close error: " + e.getMessage());
            }
        }
    }

    private static void handleUdpPacket(DatagramSocket socket, DatagramPacket packet) {
        try {
            String received = new String(packet.getData(), 0, packet.getLength());
            System.out.println("[SERVER] Received UDP: " + received);
            
            // BUILD RESPONSE
            String response = "{\"status\":\"received\",\"your_message\":" + received + "}";
            byte[] responseData = response.getBytes();
            
            // CRITICAL: USE PACKET'S ADDRESS/PORT FOR REPLY
            DatagramPacket responsePacket = new DatagramPacket(
                responseData, 
                responseData.length, 
                packet.getAddress(),  // CLIENT'S ADDRESS
                packet.getPort()      // CLIENT'S PORT
            );
            
            socket.send(responsePacket);
            System.out.println("[SERVER] Sent UDP: " + response);
        } catch (IOException e) {
            System.err.println("UDP Error: " + e.getMessage());
        }
    }
}