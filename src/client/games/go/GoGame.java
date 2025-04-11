package client.games.go;

import client.games.GameInterface;
import org.json.JSONArray;
import org.json.JSONObject;

/** For testing GameClient code.
 * Not actual implementation
 */
public class GoGame implements GameInterface {
    private JSONObject gameState;
    private int playerOneTurns = 0;
    private int playerTwoTurns = 0;

    public GoGame() {
        gameState = new JSONObject();
        gameState.put("gameType", "Go");
        // Initialize with an empty moves array.
        gameState.put("moves", new JSONArray());
    }

    /**
     * Updates the game state with the new move.
     * Expected move properties: "x", "y", "player", and optional "final"
     */
    @Override
    public boolean updateGame(JSONObject move) {
        JSONArray moves = new JSONArray();
        moves.put(move);
        gameState.put("moves", moves);
        gameState.put("lastMove", move);

        // Assume Player One is "Black" and Player Two is "White" for demonstration.
        String player = move.optString("player", "");
        if (player.equalsIgnoreCase("black")) {
            playerOneTurns++;
        } else {
            playerTwoTurns++;
        }

        return move.optBoolean("final", false);
    }

    

    @Override
    public String getWinner() {
        // Dummy logic. Replace with actual win-checking logic.
        return playerOneTurns > playerTwoTurns ? "Black" : "White";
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
