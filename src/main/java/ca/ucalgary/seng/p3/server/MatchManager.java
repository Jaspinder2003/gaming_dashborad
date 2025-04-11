package ca.ucalgary.seng.p3.server;

import org.json.JSONObject;
import ca.ucalgary.seng.p3.server.Leaderboard_and_Matchmaking_Classes.PlayerStats;

import java.net.Socket;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class MatchManager {
    // Mapping from a username to its corresponding socket.
    private static Map<String, Socket> userSocketMap = new ConcurrentHashMap<>();
    // Mapping from a username to its opponent's username.
    private static Map<String, String> matchedPairs = new ConcurrentHashMap<>();

    /** Registers a connection for the user. */
    public static void addUser(String username, Socket socket) {
        userSocketMap.put(username, socket);
        System.out.println("Registered user: " + username + " at " + socket.getRemoteSocketAddress());
    }

    /** Returns the socket associated with the given username. */
    public static Socket getSocket(String username) {
        return userSocketMap.get(username);
    }

    /**
     * Once two players are matched, record the pair and notify them.
     */
    public static void addMatch(String username1, String username2) {
        matchedPairs.put(username1, username2);
        matchedPairs.put(username2, username1);
        System.out.println("Match established: " + username1 + " ↔ " + username2);

        // Prepare MATCH_FOUND messages with opponent info.
        JSONObject matchMessage1 = new JSONObject();
        matchMessage1.put("type", "MATCH_FOUND");
        matchMessage1.put("opponent", username2);
        matchMessage1.put("playerOneLocal", true);

        JSONObject matchMessage2 = new JSONObject();
        matchMessage2.put("type", "MATCH_FOUND");
        matchMessage2.put("opponent", username1);
        matchMessage2.put("playerOneLocal", false);

        try {
            Socket socket1 = getSocket(username1);
            Socket socket2 = getSocket(username2);

            if (socket1 != null && !socket1.isClosed()) {
                PrintWriter out1 = new PrintWriter(socket1.getOutputStream(), true);
                out1.println(matchMessage1.toString());
            }
            if (socket2 != null && !socket2.isClosed()) {
                PrintWriter out2 = new PrintWriter(socket2.getOutputStream(), true);
                out2.println(matchMessage2.toString());
            }
        } catch (IOException e) {
            System.err.println("Error sending MATCH_FOUND message: " + e.getMessage());
        }
    }

    /** Returns the opponent's username for the given username. */
    public static String getOpponentUsername(String username) {
        return matchedPairs.get(username);
    }

    /** Returns the socket for the opponent of the given username. */
    public static Socket getOpponentSocket(String username) {
        String opponent = getOpponentUsername(username);
        if (opponent != null) {
            return getSocket(opponent);
        }
        return null;
    }

    /** Removes the mapping for a user (and its match if applicable) when disconnecting. */
    public static void removeUser(String username) {
        userSocketMap.remove(username);
        String opponent = matchedPairs.remove(username);
        if (opponent != null) {
            matchedPairs.remove(opponent);
        }
    }

    // Change the mapping to store the JSON results.
    private static Map<String, JSONObject> confirmWinner = new ConcurrentHashMap<>();

    /**
     * Save the final game results from a client.
     *
     * @param results A JSONObject containing:
     *                - "username": the player's username.
     *                - "gameType": the game identifier.
     *                - "winner": the username of the winning player.
     *                - Optionally, "playerOneTurns" or "playerTwoTurns" for turn count.
     */
    public static void addWinnerInfo(JSONObject results) {
        String username = results.getString("username");
        confirmWinner.put(username, results);
        System.out.println("Recorded results for " + username + ": " + results.toString());
    }

    /**
     * Confirms if both clients have the same final result (game type, winner, turns if applicable)
     * before updating player stats.
     *
     * @param username the username of the client that just submitted results.
     */
    public static void confirmEnding(String username) throws IOException {
        String opponent = getOpponentUsername(username);
        if (confirmWinner.containsKey(username) && confirmWinner.containsKey(opponent)) {
            JSONObject userResult = confirmWinner.get(username);
            JSONObject opponentResult = confirmWinner.get(opponent);

            // Verify that both players reported results for the same game.
            if (userResult.getString("gameType").equals(opponentResult.getString("gameType"))) {
                // Compare the reported winners using string content equality.
                if (userResult.getString("winner").equals(opponentResult.getString("winner"))) {
                    int turns = 0;
                    // Use turn information if present. Either key may be available.
                    if (userResult.has("playerOneTurns")) {
                        turns = userResult.getInt("playerOneTurns");
                    } else if (userResult.has("playerTwoTurns")) {
                        turns = userResult.getInt("playerTwoTurns");
                    }

                    // Determine the outcome relative to the provided username.
                    boolean player1Won = username.equals(userResult.getString("winner"));
                    // Update the player statistics using the collected data.
                    PlayerStats.updatePlayerStats(username, opponent, player1Won, userResult.getString("gameType"), turns);

                    System.out.println("Game ending confirmed and stats updated for " + username + " and " + opponent);

                    // Clean up the results so they aren’t processed again.
                    confirmWinner.remove(username);
                    confirmWinner.remove(opponent);
                } else {
                    System.err.println("Mismatch in winner reported for " + username + " and " + opponent);
                }
            } else {
                System.err.println("Mismatch in game type reported by " + username + " and " + opponent);
            }
        }
    }
}
