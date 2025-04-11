package ca.ucalgary.seng.p3.server.gamelogic.go;

import ca.ucalgary.seng.p3.server.gamelogic.GameInterface;
import ca.ucalgary.seng.p3.server.gamelogic.GeneralPlayer;

public class GoGame implements GameInterface {
    @Override
    public GeneralPlayer getPlayerOne() {
        return null;
    }

    @Override
    public GeneralPlayer getPlayerTwo() {
        return null;
    }

    @Override
    public int getWinner() {
        return 0;
    }

    @Override
    public int getPlayerOneTurns() {
        return 0;
    }

    @Override
    public int getPlayerTwoTurns() {
        return 0;
    }
}
