package client.games.connect4;

import client.games.GameInterface;
import org.json.JSONArray;
import org.json.JSONObject;

/** For testing GameClient code.
 * Not actual implementation
 */
public class Connect4Game implements GameInterface {
    private JSONObject gameState;
    private int playerOneTurns = 0;
    private int playerTwoTurns = 0;

    public Connect4Game() {
        gameState = new JSONObject();
        gameState.put("gameType", "Connect4");
        // Initialize with an empty moves array.
        gameState.put("moves", new JSONArray());
    }

    /**
     * Updates the game state with the new move.
     * Expected move properties: "column", "player", and optional "final"
     */
    @Override
    public boolean updateGame(JSONObject move) {
        JSONArray moves = new JSONArray();
        moves.put(move);
        gameState.put("moves", moves);
        gameState.put("lastMove", move);

        // For demonstration, assume "Red" is Player One.
        String player = move.optString("player", "");
        if (player.equalsIgnoreCase("red")) {
            playerOneTurns++;
        } else {
            playerTwoTurns++;
        }

        return move.optBoolean("final", false);
    }

    @Override
    public String getWinner() {
        // Dummy logic. Replace with real win-checking.
        return playerOneTurns > playerTwoTurns ? "Red" : "Yellow";
    }

    @Override
    public int getPlayerOneTurns() {
        return playerOneTurns;
    }

    @Override
    public int getPlayerTwoTurns() {
        return playerTwoTurns;
    }
}
