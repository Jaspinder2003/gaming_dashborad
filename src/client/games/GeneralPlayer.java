package client.games;

import client.ClientNetworkManager;
import org.json.JSONObject;
import client.gui.GameController;

public interface GeneralPlayer {

    void setNetwork(ClientNetworkManager network);

    void setGUI(GameController<?> gui);

    /**
     * Updates the game state with the new move.
     * Returns true if this move ends the game.
     */
    boolean updateGame(JSONObject move);
}