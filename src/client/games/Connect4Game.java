package client.games;

import client.games.GameInterface;
import org.json.JSONArray;
import org.json.JSONObject;

public class Connect4Game implements GameInterface {
    private JSONObject gameState;

    public Connect4Game() {
        gameState = new JSONObject();
        gameState.put("gameType", "Connect4");
        gameState.put("moves", new JSONArray());
    }

    @Override
    public void processMove(JSONObject move) {
        if (!move.has("column") || !move.has("player")) {
            throw new IllegalArgumentException("Invalid move for Connect4. Required: column, player");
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
        // Insert Connect4 game-over logic here.
        return false;
    }

    @Override
    public String getWinner() {
        return "none";
    }

    @Override
    public JSONObject parseMove(String input) throws Exception {
        // Expected format: "column player" (e.g. "3 Red")
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length != 2) {
            throw new Exception("Expected format: <column> <player>");
        }
        int column;
        try {
            column = Integer.parseInt(tokens[0]);
        } catch(NumberFormatException e) {
            throw new Exception("Column must be an integer");
        }
        String player = tokens[1];
        JSONObject move = new JSONObject();
        move.put("column", column);
        move.put("player", player);
        return move;
    }
}
