package server;



import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class ClientHandler implements Runnable {
    private final BufferedReader in;
    private final PrintWriter out;
    private final ChatRoom chatRoom;
    private final User user;
    private final Gson gson = new Gson();

    public ClientHandler(BufferedReader in, PrintWriter out, ChatRoom chatRoom, User user) {
        this.in = in;
        this.out = out;
        this.chatRoom = chatRoom;
        this.user = user;
    }

    @Override
    public void run() {
        try {
            String jsonLine;
            System.out.println("[SERVER] Waiting for client message...");
            while ((jsonLine = in.readLine()) != null) {
                System.out.println("[SERVER] Received: " + jsonLine);
                Message message = gson.fromJson(jsonLine, Message.class);
                chatRoom.broadcast(message);
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + e.getMessage());
        }
    }

    public void sendMessage(Message message) {
        String json = gson.toJson(message);
        out.println(json);
    }
}
