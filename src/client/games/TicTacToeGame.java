package client.games;

import client.games.GameInterface;
import org.json.JSONArray;
import org.json.JSONObject;

public class TicTacToeGame implements GameInterface {
    private JSONObject gameState;

    public TicTacToeGame() {
        gameState = new JSONObject();
        gameState.put("gameType", "TicTacToe");
        gameState.put("moves", new JSONArray());
    }

    @Override
    public void processMove(JSONObject move) {
        if (!move.has("row") || !move.has("col") || !move.has("player")) {
            throw new IllegalArgumentException("Invalid move for TicTacToe. Required: row, col, player");
        }
        gameState.append("moves", move);
        gameState.put("lastMove", move);
    }

    @Override
    public JSONObject getGameState() {
        return gameState;
    }

    @Override
    public boolean isGameOver() {
        // Insert TicTacToe game-over logic here.
        return false;
    }

    @Override
    public String getWinner() {
        return "none";
    }

    @Override
    public JSONObject parseMove(String input) throws Exception {
        // Expected format: "row col player" (e.g. "1 1 X")
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length != 3) {
            throw new Exception("Expected format: <row> <col> <player>");
        }
        int row, col;
        try {
            row = Integer.parseInt(tokens[0]);
            col = Integer.parseInt(tokens[1]);
        } catch(NumberFormatException e) {
            throw new Exception("Row and column must be integers");
        }
        String player = tokens[2];
        JSONObject move = new JSONObject();
        move.put("row", row);
        move.put("col", col);
        move.put("player", player);
        return move;
    }
}
