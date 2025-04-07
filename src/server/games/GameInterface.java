package server.games;

import org.json.JSONObject;

public interface GameInterface {
    JSONObject getGameState();
    JSONObject processMove(String playerId, JSONObject moveData);
    boolean isGameOver();
    String getWinner();
    int getPlayerNumber(String playerId);
}