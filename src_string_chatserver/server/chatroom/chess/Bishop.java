package main.java.server.gamelogic.chess;

import java.util.List;

public class Bishop extends Piece {

    public Bishop(Player player, boolean isOnKingsSide) {
        super(player,3);
        if (isWhite) {
            if (isOnKingsSide) position = ChessGame.board[0][5];
            else position = ChessGame.board[0][2];
        }
        else {
            if (isOnKingsSide) position = ChessGame.board[7][5];
            else position = ChessGame.board[7][2];
        }
    }

    @Override
    public List<Square> findMoveOptions() {
        if (moveOptionsUpdated) return moveOptions;
        // Update moveOptions
        return moveOptions;
    }
}
