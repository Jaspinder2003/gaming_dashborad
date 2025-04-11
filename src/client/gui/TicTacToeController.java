package client.gui;

import client.game_to_gui_commands.tictactoe.ShowMove;

import client.games.GeneralPlayer;
import client.games.tictactoe.Player;

/** For testing GameClient code.
 * Not actual implementation
 */
public class TicTacToeController implements GameController<ShowMove> {
    Player player;

    public TicTacToeController(GeneralPlayer player) {
        if (player instanceof Player tttPlayer) this.player = tttPlayer;
    }

    @Override
    public void updateGUI(ShowMove guiUpdateInfo) {

    }
}

