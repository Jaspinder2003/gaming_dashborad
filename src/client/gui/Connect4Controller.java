package client.gui;

import client.game_to_gui_commands.connect4.ShowMove;

import client.games.GeneralPlayer;
import client.games.connect4.Player;

/** For testing GameClient code.
 * Not actual implementation
 */
public class Connect4Controller implements GameController<ShowMove> {
    Player player;

    public Connect4Controller(GeneralPlayer player) {
        if (player instanceof Player connect4Player) this.player = connect4Player;
    }

    @Override
    public void updateGUI(ShowMove guiUpdateInfo) {

    }
}
