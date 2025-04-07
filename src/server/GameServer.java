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
            server.start(8080, (wrapper) -> {
                try {
                    // Retrieve the originating socket and the JSON message.
                    Socket clientSocket = (Socket) wrapper.get("socket");
                    JSONObject data = wrapper.getJSONObject("data");
                    System.out.println("Received from client " + clientSocket.getRemoteSocketAddress()
                            + ": " + data.toString());

                    // Check if this client is matched with an opponent.
                    Socket opponentSocket = MatchManager.getOpponent(clientSocket);
                    if (opponentSocket != null && !opponentSocket.isClosed()) {
                        // Forward the message to the opponent.
                        PrintWriter out = new PrintWriter(opponentSocket.getOutputStream(), true);
                        out.println(data.toString());
                        System.out.println("Forwarded message to opponent: " + opponentSocket.getRemoteSocketAddress());
                    } else {
                        // If not matched (or no opponent available), you may send an error or do nothing.
                        System.out.println("No opponent found for " + clientSocket.getRemoteSocketAddress());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            System.out.println("Multi-Client Server running...");
            System.in.read(); // Keeps the server alive until input is provided.
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            server.stop();
        }
    }
}
