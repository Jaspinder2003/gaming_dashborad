package commonfiles.commands.chess.GameLogic_to_GUI;

import commonfiles.commands.chess.ChessCommand;

import java.util.ArrayList;

public class Select extends ChessCommand {
    public String squareToDeselect;      // Ex: b6, h4       May not be necessary if GUI keeps track of selected square
    public ArrayList<String> moveOptions;       // Squares to highlight as move options for the newly selected piece

    public Select() {
        super("SELECT");
    }
}
