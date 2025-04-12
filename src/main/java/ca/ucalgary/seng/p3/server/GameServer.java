package ca.ucalgary.seng.p3.server;

import ca.ucalgary.seng.p3.server.Leaderboard_and_Matchmaking_Classes.MatchmakingLogic;
import org.json.JSONObject;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
// Ensure MatchManager is imported


public class GameServer {

    // Maintain separate matchmaking instances per game type (unchanged).
    private static Map<String, MatchmakingLogic> matchmakingInstances = new HashMap<>();

    static {
        // Initialize your existing matchmaking logic for each game.
        matchmakingInstances.put("chess", new MatchmakingLogic("chess"));
        matchmakingInstances.put("connect4", new MatchmakingLogic("connect4"));
        matchmakingInstances.put("go", new MatchmakingLogic("go"));
        matchmakingInstances.put("tictactoe", new MatchmakingLogic("tictactoe"));
    }

    public static void main(String[] args) {
        new GameServer().start();
    }

    public void start() {
        ServerNetworkManager server = new ServerNetworkManager();

        try {
            server.start(8080, (wrapper) -> {
                try {
                    Socket clientSocket = (Socket) wrapper.get("socket");
                    JSONObject data = wrapper.getJSONObject("data");
                    System.out.println("Received from " + clientSocket.getRemoteSocketAddress() + ": " + data);

                    String type = data.optString("type", "");

                    if (type.equals("MATCH_REQUEST")) {
                        // A client is requesting matchmaking.
                        String username = data.getString("username");
                        String gameType = data.getString("gameType");
                        // First, register the user's socket.
                        MatchManager.addUser(username, clientSocket);
                        // Now add the player to the matchmaking queue.
                        MatchmakingLogic mm = matchmakingInstances.get(gameType.toLowerCase());
                        if (mm != null) {
                            // Your matchmaking code remains unchanged.
                            mm.playerQueuesForGame(username);
                        }
                    } else if (type.equals("GAME_OVER")) {
                        String username = data.getString("username");

                        JSONObject results = new JSONObject();
                        results.put("username", username);
                        results.put("gameType", data.getString("gameType"));
                        results.put("winner", data.getString("winner"));

                        // Modify the original data.
                        data.remove("winner");
                        data.remove("gameType");
                        data.put("type", "GAME_UPDATE");

                        // Retrieve number of turns taken by the client and add to results.
                        if (data.has("playerOneTurns")) {
                            results.put("playerOneTurns", data.getInt("playerOneTurns"));
                            data.remove("playerOneTurns");
                        } else if (data.has("playerTwoTurns")) {
                            results.put("playerTwoTurns", data.getInt("playerTwoTurns"));
                            data.remove("playerTwoTurns");
                        }

                        // Pass the JSON results into MatchManager.
                        MatchManager.addWinnerInfo(results);
                        // Attempt to confirm the game ending now.
                        MatchManager.confirmEnding(username);

                        // Look up the opponent's socket.
                        Socket opponentSocket = MatchManager.getOpponentSocket(username);
                        if (opponentSocket != null && !opponentSocket.isClosed()) {
                            PrintWriter out = new PrintWriter(opponentSocket.getOutputStream(), true);
                            out.println(data.toString());
                            System.out.println("Forwarded update from " + username + " to opponent.");
                        } else {
                            System.out.println("No opponent found for " + username + ".");
                        }

                    } else if (type.equals("GAME_UPDATE")) {
                        // A client is sending a game update meant for its opponent.
                        String username = data.getString("username");

                        // Look up the opponent's socket.
                        Socket opponentSocket = MatchManager.getOpponentSocket(username);
                        if (opponentSocket != null && !opponentSocket.isClosed()) {
                            PrintWriter out = new PrintWriter(opponentSocket.getOutputStream(), true);
                            out.println(data.toString());
                            System.out.println("Forwarded update from " + username + " to opponent.");
                        } else {
                            System.out.println("No opponent found for " + username + ".");
                        }
                    } else {
                        System.out.println("Unknown message type received: " + type);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            System.out.println("Server with matchmaking relay running...");
            System.in.read(); // Keep the server running until input.
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            server.stop();
        }
    }
}
