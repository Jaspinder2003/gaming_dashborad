
package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPserver {
    private static final int PORT = 12345;

    public static void main(String[] args) {
        ChatRoom chatRoom = new ChatRoom();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, chatRoom);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
