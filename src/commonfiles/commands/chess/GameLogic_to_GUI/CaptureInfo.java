package commonfiles.commands.chess.GameLogic_to_GUI;

import java.util.List;

public class CaptureInfo {
    public List<String> newCapturedPieces;      // For displaying the move maker's updated list of captured pieces
    public char capturedPieceType;      // May not be needed, but here just in case
    public boolean advantageWhite;      // Determines who has material advantage
    public int materialAdvantage;       // Determines what that material advantage is

    // Note: GUI may either use "newCapturedPieces" to redisplay the captured pieces of the move maker
    // from scratch, or write slightly more sophisticated code that is capable of using "capturedPieceType"
    // to update the move maker's list of captured pieces
}
