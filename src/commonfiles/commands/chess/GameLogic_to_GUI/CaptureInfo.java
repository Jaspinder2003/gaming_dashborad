package commonfiles.commands.chess.GameLogic_to_GUI;

import java.util.List;

public class CaptureInfo {
    public char capturedPieceType; // Determines which captured piece type's label to increment by one

    public CaptureInfo(char capturedPieceType) {
        this.capturedPieceType = capturedPieceType;
    }
}
