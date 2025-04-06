package server.games;

import org.json.JSONObject;

public interface GameInterface {
    JSONObject processMove(String playerId, JSONObject moveData);
    JSONObject getGameState();
    boolean isGameOver();
    String getWinner();
    int getPlayerNumber(String playerId);
}