package server;

import org.json.JSONObject;
import java.io.IOException;
import java.io.PrintWriter;

public class GameServer {
    private final GameManager gameManager = new GameManager();

    public static void main(String[] args) {
        new GameServer().start();
    }

    public void start() {
        ServerNetworkManager server = new ServerNetworkManager();

        try {
            server.start(8080, (socket, json) -> {
                String type = json.getString("type");
                String playerId = json.getString("playerId");
                PrintWriter out = socket.getOutputStream();

                try {
                    switch (type) {
                        case "CREATE_LOBBY":
                            handleCreateLobby(playerId, json, out);
                            break;
                        case "JOIN_LOBBY":
                            handleJoinLobby(playerId, json, out);
                            break;
                        case "MAKE_MOVE":
                            handleMakeMove(playerId, json, out);
                            break;
                        default:
                            sendError(out, "Unknown command");
                    }
                } catch (Exception e) {
                    sendError(out, "Processing error: " + e.getMessage());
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