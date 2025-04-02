package commonfiles.commands.chess.GameLogic_to_GUI;

import commonfiles.commands.chess.ChessCommand;

public class Deselect extends ChessCommand {
    public String squareToDeselect;      // Ex: b6, h4       May not be necessary if GUI keeps track of selected square

    // Deselect the selected square if there is one. Do nothing otherwise.

    public Deselect() {
        super("DESELECT");
    }
}
