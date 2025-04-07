package client.games;

import org.json.JSONObject;

public interface GameInterface {
    void processMove(JSONObject move);
    JSONObject getGameState();
    boolean isGameOver();
    String getWinner();
    JSONObject parseMove(String input) throws Exception;
}
