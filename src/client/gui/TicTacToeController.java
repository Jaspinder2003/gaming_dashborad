package client.gui;

import client.game_to_gui_commands.tictactoe.ShowMove;

import client.games.tictactoe.TicTacToePlayer;

/** For testing GameClient code.
 * Not actual implementation
 */
public class TicTacToeController implements GameController<ShowMove> {
    TicTacToePlayer player;

    public TicTacToeController(TicTacToePlayer player) {
        this.player = player;
    }

    @Override
    public void updateGUI(ShowMove guiUpdateInfo) {

    }
}

