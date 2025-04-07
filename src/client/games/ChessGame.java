package client.games;

import client.games.GameInterface;
import org.json.JSONArray;
import org.json.JSONObject;

public class ChessGame implements GameInterface {
    private JSONObject gameState;

    public ChessGame() {
        gameState = new JSONObject();
        gameState.put("gameType", "Chess");
        gameState.put("moves", new JSONArray());
    }

    @Override
    public void processMove(JSONObject move) {
        if (!move.has("piece") || !move.has("from") || !move.has("to") || !move.has("player")) {
            throw new IllegalArgumentException("Invalid move for Chess. Required: piece, from, to, player");
        }
        gameState.append("moves", move);
    }

    @Override
    public JSONObject getGameState() {
        return gameState;
    }

    @Override
    public boolean isGameOver() {
        // Insert Chess game-over logic here.
        return false;
    }

    @Override
    public String getWinner() {
        return "none";
    }

    @Override
    public JSONObject parseMove(String input) throws Exception {
        // Expected format: "piece from to player" (e.g. "Pawn e2 e4 White")
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length != 4) {
            throw new Exception("Expected format: <piece> <from> <to> <player>");
        }
        String piece = tokens[0];
        String from = tokens[1];
        String to = tokens[2];
        String player = tokens[3];
        JSONObject move = new JSONObject();
        move.put("piece", piece);
        move.put("from", from);
        move.put("to", to);
        move.put("player", player);
        return move;
    }
}
