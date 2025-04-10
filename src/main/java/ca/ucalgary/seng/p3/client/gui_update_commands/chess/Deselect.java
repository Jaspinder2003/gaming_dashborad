package ca.ucalgary.seng.p3.client.gui_update_commands.chess;

public class Deselect implements ChessGuiUpdateInfo {
    public String squareToDeselect;      // Ex: b6, h4       May not be necessary if GUI keeps track of selected square

    // Deselect the selected square if there is one. Do nothing otherwise.
}
