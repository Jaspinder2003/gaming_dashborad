package client.games;

import client.games.GameInterface;
import org.json.JSONArray;
import org.json.JSONObject;

public class GoGame implements GameInterface {
    private JSONObject gameState;

    public GoGame() {
        gameState = new JSONObject();
        gameState.put("gameType", "Go");
        gameState.put("moves", new JSONArray());
    }

    @Override
    public void processMove(JSONObject move) {
        if (!move.has("x") || !move.has("y") || !move.has("player")) {
            throw new IllegalArgumentException("Invalid move for Go. Required: x, y, player");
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
        // Insert Go game-over logic here.
        return false;
    }

    @Override
    public String getWinner() {
        return "none";
    }

    @Override
    public JSONObject parseMove(String input) throws Exception {
        // Expected format: "x y player" (e.g. "3 3 Black")
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length != 3) {
            throw new Exception("Expected format: <x> <y> <player>");
        }
        int x, y;
        try {
            x = Integer.parseInt(tokens[0]);
            y = Integer.parseInt(tokens[1]);
        } catch(NumberFormatException e) {
            throw new Exception("x and y must be integers");
        }
        String player = tokens[2];
        JSONObject move = new JSONObject();
        move.put("x", x);
        move.put("y", y);
        move.put("player", player);
        return move;
    }
}
