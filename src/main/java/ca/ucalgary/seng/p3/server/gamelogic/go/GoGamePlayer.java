package ca.ucalgary.seng.p3.server.gamelogic.go;

import ca.ucalgary.seng.p3.server.gamelogic.GeneralPlayer;

public class GoGamePlayer implements GeneralPlayer {
    @Override
    public void setNetwork(ClientNetworkManager network) {

    }

    @Override
    public void setGUI(GameController<?> gui) {

    }

    @Override
    public boolean updateGame(JSONObject move) {
        return false;
    }
}
