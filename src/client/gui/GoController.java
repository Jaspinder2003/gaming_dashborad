package client.gui;

import client.game_to_gui_commands.go.ShowMove;

import client.games.go.GoPlayer;

/** For testing GameClient code.
 * Not actual implementation
 */
public class GoController implements GameController<ShowMove> {
    GoPlayer player;

    public GoController(GoPlayer player) {
        this.player = player;
    }

    @Override
    public void updateGUI(ShowMove guiUpdateInfo) {

    }
}

