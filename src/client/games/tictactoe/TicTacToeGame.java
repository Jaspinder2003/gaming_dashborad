package client.games.tictactoe;

import client.games.GameInterface;
import org.json.JSONArray;
import org.json.JSONObject;

public class TicTacToeGame implements GameInterface {
    private JSONObject gameState;
    private int playerOneTurns = 0;
    private int playerTwoTurns = 0;

    public TicTacToeGame() {
        gameState = new JSONObject();
        gameState.put("gameType", "TicTacToe");
        // Initialize with an empty moves array.
        gameState.put("moves", new JSONArray());
    }

    /**
     * Updates the game state with the new move.
     * Expected move properties: "row", "col", "player", and optional "final"
     */
    @Override
    public boolean updateGame(JSONObject move) {
        JSONArray moves = new JSONArray();
        moves.put(move);
        gameState.put("moves", moves);
        gameState.put("lastMove", move);

        // Assume "X" is player one.
        String player = move.optString("player", "");
        if (player.equalsIgnoreCase("x")) {
            playerOneTurns++;
        } else {
            playerTwoTurns++;
        }

        return move.optBoolean("final", false);
    }

    @Override
    public String getWinner() {
        // Dummy logic. Replace with actual win-checking logic.
        return playerOneTurns > playerTwoTurns ? "X" : "O";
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
