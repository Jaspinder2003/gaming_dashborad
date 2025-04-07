
package main.java.server;

import java.io.*;
import java.net.Socket;

public class TCPserverLoadTester {
    public static void main(String[] args) {
        // Dummy simulation for load testing
    }

    private static ClientHandler createHandler(Socket clientSocket, ChatRoom chatRoom) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
        User user = new User("test_user_" + clientSocket.getPort());
        ClientHandler handler = new ClientHandler(in, out, chatRoom, user);
        user.setHandler(handler);
        return handler;
    }
}
