package server.games;

import org.json.JSONObject;

public class Connect4Game implements GameInterface {
    private String player1;
    private String player2;

    public Connect4Game(String player1, String player2) {
    }
    // ... other fields ...

    @Override
    public JSONObject processMove(String playerId, JSONObject moveData) {
        return null;
    }

    @Override
    public JSONObject getGameState() {
        return null;
    }

    @Override
    public boolean isGameOver() {
        return false;
    }

    @Override
    public String getWinner() {
        return "";
    }

    @Override
    public int getPlayerNumber(String playerId) {
        if (playerId.equals(player1)) {
            return 1;
        } else if (playerId.equals(player2)) {
            return 2;
        }
        throw new IllegalArgumentException("Player not in this game");
    }
    // ... rest of the implementation ...
}