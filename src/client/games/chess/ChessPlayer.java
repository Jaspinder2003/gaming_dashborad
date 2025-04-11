package client.games.chess;

import client.ClientNetworkManager;
import client.games.GeneralPlayer;
import client.gui.ChessController;
import client.gui.GameController;
import org.json.JSONObject;


/** For testing GameClient code.
 * Not actual implementation
 */
public class ChessPlayer implements GeneralPlayer {
    ChessGame game;
    ClientNetworkManager network;
    ChessController gui;

    public void setNetwork(ClientNetworkManager network) {
        this.network = network;
    }

    public void setGUI(GameController<?> gui) {
        if (gui instanceof ChessController cc) this.gui = cc;
    }

    public boolean updateGame(JSONObject update) {
        // Update game and gui
        return game.gameOver;
    }
}
