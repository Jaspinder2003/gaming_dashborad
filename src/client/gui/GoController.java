package client.gui;

import client.game_to_gui_commands.go.ShowMove;

import client.games.GeneralPlayer;
import client.games.go.Player;

/** For testing GameClient code.
 * Not actual implementation
 */
public class GoController implements GameController<ShowMove> {
    Player player;

    public GoController(GeneralPlayer player) {
        if (player instanceof Player goPlayer) this.player = goPlayer;
    }

    @Override
    public void updateGUI(ShowMove guiUpdateInfo) {

    }
}

