package client.gui;

import client.game_to_gui_commands.chess.ShowMove;

import client.games.chess.Player;
import client.games.GeneralPlayer;

/** For testing GameClient code.
 * Not actual implementation
 */
public class ChessController implements GameController<ShowMove> {
    Player player;

    public ChessController(GeneralPlayer player) {
        if (player instanceof Player chessPlayer) this.player = chessPlayer;
    }

    @Override
    public void updateGUI(ShowMove guiUpdateInfo) {

    }
}