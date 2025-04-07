package client.games;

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
    public JSONObject getGameState() {
        return gameState;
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

    /**
     * Parses input into a move JSONObject.
     * Expected format: "row col player [final]"
     * E.g., "1 1 X final"
     */
    @Override
    public JSONObject parseMove(String input) throws Exception {
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length < 3) {
            throw new Exception("Expected format: <row> <col> <player> [final]");
        }
        int row, col;
        try {
            row = Integer.parseInt(tokens[0]);
            col = Integer.parseInt(tokens[1]);
        } catch (NumberFormatException e) {
            throw new Exception("Row and column must be integers");
        }
        String player = tokens[2];
        JSONObject move = new JSONObject();
        move.put("row", row);
        move.put("col", col);
        move.put("player", player);
        if (tokens.length >= 4 && tokens[3].equalsIgnoreCase("final")) {
            move.put("final", true);
        }
        return move;
    }
}
