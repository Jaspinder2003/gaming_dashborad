package server;

import org.json.JSONObject;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class GameServer {
    public static void main(String[] args) {
        new GameServer().start();
    }

    public void start() {
        ServerNetworkManager server = new ServerNetworkManager();

        try {
            server.start(8080, (message) -> {
                try {
                    Socket socket = (Socket) message.get("socket");
                    JSONObject data = message.getJSONObject("data");
                    System.out.println("Received from client: " + data.toString());

                    // Echo back the received message for acknowledgment/logging.
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    out.println(data.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            System.out.println("Server running...");
            // Keep the server running until user input (press Enter to exit)
            System.in.read();
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            server.stop();
        }
    }
}
