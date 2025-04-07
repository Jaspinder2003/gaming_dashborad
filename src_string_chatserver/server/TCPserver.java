
package main.java.server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPserver {
    public static void main(String[] args) {
        int port = 12345;
        ChatRoom chatRoom = new ChatRoom();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("TCP Server is running on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected");

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Enter your username: ");
                String username = in.readLine();

                User user = new User(username);
                ClientHandler handler = new ClientHandler(in, out, chatRoom, user);
                user.setHandler(handler);

                chatRoom.join(user);

                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
