package ca.ucalgary.seng.p3.client.gamelogic;

import org.json.JSONObject;

public interface GameInterface {

    GeneralPlayer getPlayerOne();

    GeneralPlayer getPlayerTwo();

    /**
     * Updates the game state with the new move.
     * Returns true if this move ends the game.
     */
    boolean updateGame(JSONObject move);

    /**
     * Returns the final winner's name.
     */
    String getWinner();

    /**
     * Returns the number of turns played by Player One.
     */
    int getPlayerOneTurns();

    /**
     * Returns the number of turns played by Player Two.
     */
    int getPlayerTwoTurns();
}
