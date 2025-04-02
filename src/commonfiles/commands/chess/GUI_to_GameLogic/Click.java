package commonfiles.commands.chess.GUI_to_GameLogic;

import commonfiles.commands.chess.ChessCommand;

public class Click extends ChessCommand {
    public String squareName;       // Ex: b6, h4

    // When a square is clicked, send associated square name in Click command to server

    public Click() {
        super("CLICK");
    }
}
