package ca.ucalgary.seng.p3.client.controllers;

import ca.ucalgary.seng.p3.client.gamelogic.GameInterface;

// /** @param <T> The game-specific class meant for holding the info needed by the gui to present the new game state as a result of a move. */
public interface GameController {   // add <T> if you include updateGUI
    GameInterface getGame();

    // void updateGUI(T guiUpdateInfo);
}
