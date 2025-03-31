package server.gamelogic.chess;

import java.util.List;

public abstract class Piece implements IPiece{
//    ChessGame game;
    final Player player;
    final boolean isWhite;
    final int value;
    Square position;
    List<Square> moveOptions;
    List<Square> attackedSquares;
    String pinLine;     // "R" = rank, "F" = file,
                        // "LH" diagonal going from low rank and file to high rank and file
                        // "RF" diagonal going from high rank and low file to low rank and high file

    public Piece(Player player, int value) {
        this.player = player;
        isWhite = player.playsForWhite;
        this.value = value;
    }

    public Piece(Player player, int value, Square position) {
        this(player, value);
        this.position = position;
    }
}
