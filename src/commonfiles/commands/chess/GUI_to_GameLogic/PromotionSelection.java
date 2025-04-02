package commonfiles.commands.chess.GUI_to_GameLogic;

import commonfiles.commands.chess.ChessCommand;

public class PromotionSelection extends ChessCommand {
    public char pieceType;  // Four Choices: Q = Queen, R = Rook, B = Bishop, N = Knight

    // Sent the char value representing the piece type the user pressed on from
    // the four-option menu presented to them as a response to the client receiving a
    // GetPromotionType command from the server

    public PromotionSelection() {
        super("PROMOTION");
    }
}
