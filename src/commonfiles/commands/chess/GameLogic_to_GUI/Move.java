package commonfiles.commands.chess.GameLogic_to_GUI;

import commonfiles.commands.chess.ChessCommand;

public class Move extends ChessCommand {
    public boolean whiteMoved;      // Determines colour of piece symbols that fill squares
    public String squareToEmpty;        // Ex: b6, h4       May not be necessary for GUI on which move was made if it keeps track of selected square
    public String squareToFill;     // Only needed by GUI on which move wasn't made
    public char pieceType;      // K = King, Q = Queen, R = Rook, B = Bishop, N = Knight, P = Pawn
    public int materialAdvantageIncrease;
    public CaptureInfo captureInfo;     // null if no capture
    public CastleInfo castleInfo;       // null if not a castle
    public GameOverInfo gameOverInfo;   // null if game not over

    public Move(boolean whiteMoved) {
        super("MOVE");
        this.whiteMoved = whiteMoved;
    }
}
