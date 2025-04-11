package client.gui;

import client.game_to_gui_commands.chess.ShowMove;

import client.games.chess.ChessPlayer;

/** For testing GameClient code.
 * Not actual implementation
 */
public class ChessController implements GameController<ShowMove> {
    ChessPlayer player;

    public ChessController(ChessPlayer player) {
        this.player = player;
    }

    @Override
    public void updateGUI(ShowMove guiUpdateInfo) {

    }
}