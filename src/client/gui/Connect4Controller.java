package client.gui;

import client.game_to_gui_commands.connect4.ShowMove;

import client.games.connect4.Connect4Player;

/** For testing GameClient code.
 * Not actual implementation
 */
public class Connect4Controller implements GameController<ShowMove> {
    Connect4Player player;

    public Connect4Controller(Connect4Player player) {
        this.player = player;
    }

    @Override
    public void updateGUI(ShowMove guiUpdateInfo) {

    }
}
