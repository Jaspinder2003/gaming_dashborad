package server.games;

import org.json.JSONObject;

public interface GameInterface {
    JSONObject initializeGame(String player1, String player2);
    JSONObject processMove(String playerId, JSONObject moveData);
    JSONObject getGameState();
    boolean isGameOver();
    String getWinner();
    String getGameName();
}