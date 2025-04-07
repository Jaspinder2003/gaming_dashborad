package server;

import org.json.JSONObject;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class GameServer {
    private final GameManager gameManager = new GameManager();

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
                    String type = data.getString("type");
                    String playerId = data.getString("playerId");
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                    switch (type) {
                        case "CREATE_LOBBY":
                            handleCreateLobby(playerId, data, out);
                            break;
                        case "JOIN_LOBBY":
                            handleJoinLobby(playerId, data, out);
                            break;
                        case "MAKE_MOVE":
                            handleMakeMove(playerId, data, out);
                            break;
                        default:
                            sendError(out, "Unknown command");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            System.out.println("Multi-Game Server running...");
            System.in.read();

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            server.stop();
        }
    }

    private void handleCreateLobby(String playerId, JSONObject data, PrintWriter out) {
        String gameType = data.getString("gameType");
        JSONObject response = gameManager.createLobby(playerId, gameType);
        out.println(response.toString());
    }

    private void handleJoinLobby(String playerId, JSONObject data, PrintWriter out) {
        String lobbyId = data.getString("lobbyId");
        JSONObject response = gameManager.joinLobby(playerId, lobbyId);
        out.println(response.toString());
    }

    private void handleMakeMove(String playerId, JSONObject data, PrintWriter out) {
        String gameId = data.getString("gameId");
        JSONObject move = data.getJSONObject("move");
        JSONObject response = gameManager.processGameMove(gameId, playerId, move);
        out.println(response.toString());
    }

    private void sendError(PrintWriter out, String message) {
        JSONObject response = new JSONObject();
        response.put("status", "error");
        response.put("message", message);
        out.println(response.toString());
    }
}