package ca.ucalgary.seng.p3.client.controllers;

import ca.ucalgary.seng.p3.client.game_to_gui_commands.GeneralShowMove;

public interface GameController {
    void updateGUI(GeneralShowMove guiUpdateInfo);
}
