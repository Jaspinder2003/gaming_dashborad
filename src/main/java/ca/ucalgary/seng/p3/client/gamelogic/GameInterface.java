package ca.ucalgary.seng.p3.client.gamelogic;

import org.json.JSONObject;

public interface GameInterface {

    GeneralPlayer getPlayerOne();

    GeneralPlayer getPlayerTwo();

    /**
     * Returns the final winner's number if there is one. Otherwise, returns 0.
     */
    int getWinner();

    /**
     * Returns the number of turns played by Player One.
     */
    int getPlayerOneTurns();

    /**
     * Returns the number of turns played by Player Two.
     */
    int getPlayerTwoTurns();
}
