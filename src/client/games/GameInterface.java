package client.games;

import org.json.JSONObject;

public interface GameInterface {
    /**
     * Updates the game state with the new move.
     * Returns true if this move ends the game.
     */
    boolean updateGame(JSONObject move);

    /**
     * Returns the current game state as a JSONObject.
     */
    JSONObject getGameState();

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

    /**
     * Parses user input into a move JSONObject.
     */
    JSONObject parseMove(String input) throws Exception;

    GeneralPlayer getPlayerOne();

    GeneralPlayer getPlayerTwo();
}
