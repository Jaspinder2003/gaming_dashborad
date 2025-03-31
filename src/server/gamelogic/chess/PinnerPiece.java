package server.gamelogic.chess;

import java.util.HashMap;

public abstract class PinnerPiece extends Piece{
    HashMap<Square, String> squareToAttackLine;
    String kingAttackLine;

    public PinnerPiece(Player player, int value) {
        super(player, value);
        squareToAttackLine = new HashMap<>();
    }

    public PinnerPiece(Player player, int value, Square position) {
        super(player, value, position);
        squareToAttackLine = new HashMap<>();
    }
}
