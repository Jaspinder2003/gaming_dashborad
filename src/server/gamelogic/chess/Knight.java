package server.gamelogic.chess;

public class Knight extends Piece {

    public Knight(Player player, boolean isOnKingsSide) {
        super(player,3);
        if (isWhite) {
            if (isOnKingsSide) position = ChessGame.BOARD[0][6];
            else position = ChessGame.BOARD[0][1];
        }
        else {
            if (isOnKingsSide) position = ChessGame.BOARD[7][6];
            else position = ChessGame.BOARD[7][1];
        }
    }

    public Knight(Player player, Square position) {
        super(player,3, position);
    }

    @Override
    public void updateMoveOptions() {
        moveOptions.clear();

        if (pinLine != null) return;

        Square possibleMoveOption;

        if (position.rankIndex + 2 < 8 && position.fileIndex + 1 < 8) {
            possibleMoveOption = ChessGame.BOARD[position.rankIndex + 2][position.fileIndex + 1];
            processPossibleMoveOption(possibleMoveOption);
        }

        if (position.rankIndex + 1 < 8 && position.fileIndex + 2 < 8) {
            possibleMoveOption = ChessGame.BOARD[position.rankIndex + 1][position.fileIndex + 2];
            processPossibleMoveOption(possibleMoveOption);
        }

        if (position.rankIndex - 2 >= 0 && position.fileIndex - 1 >= 0) {
            possibleMoveOption = ChessGame.BOARD[position.rankIndex - 2][position.fileIndex - 1];
            processPossibleMoveOption(possibleMoveOption);
        }

        if (position.rankIndex - 1 >= 0 && position.fileIndex - 2 >= 0) {
            possibleMoveOption = ChessGame.BOARD[position.rankIndex - 1][position.fileIndex - 2];
            processPossibleMoveOption(possibleMoveOption);
        }

        if (position.rankIndex + 2 < 8 && position.fileIndex - 1 >= 0) {
            possibleMoveOption = ChessGame.BOARD[position.rankIndex + 2][position.fileIndex - 1];
            processPossibleMoveOption(possibleMoveOption);
        }

        if (position.rankIndex + 1 < 8 && position.fileIndex - 2 >= 0) {
            possibleMoveOption = ChessGame.BOARD[position.rankIndex + 1][position.fileIndex - 2];
            processPossibleMoveOption(possibleMoveOption);
        }

        if (position.rankIndex - 2 >= 0 && position.fileIndex + 1 < 8) {
            possibleMoveOption = ChessGame.BOARD[position.rankIndex - 2][position.fileIndex + 1];
            processPossibleMoveOption(possibleMoveOption);
        }

        if (position.rankIndex - 1 >= 0 && position.fileIndex + 2 < 8) {
            possibleMoveOption = ChessGame.BOARD[position.rankIndex - 1][position.fileIndex + 2];
            processPossibleMoveOption(possibleMoveOption);
        }
    }

    private void processPossibleMoveOption(Square possibleMoveOption) {
        Piece pieceOnSquare = player.game.boardLayout.get(possibleMoveOption);
        if (player.king.attacker == null && (pieceOnSquare == null || pieceOnSquare.player == player.opponent))
                moveOptions.add(possibleMoveOption);
        else {
            if (pieceOnSquare == player.king.attacker) moveOptions.add(possibleMoveOption);
            else if (pieceOnSquare == null && player.king.attacker instanceof PinnerPiece p) {
                if (p.kingAttackLine.equals(p.squareToAttackLine.get(possibleMoveOption)))
                    moveOptions.add(possibleMoveOption);
            }
        }
    }

    @Override
    public void updateAttackedSquares() {
        attackedSquares.clear();
        Square attackedSquare;

        if (position.rankIndex + 2 < 8 && position.fileIndex + 1 < 8) {
            attackedSquare = ChessGame.BOARD[position.rankIndex + 2][position.fileIndex + 1];
            attackedSquares.add(attackedSquare);
        }

        if (position.rankIndex + 1 < 8 && position.fileIndex + 2 < 8) {
            attackedSquare = ChessGame.BOARD[position.rankIndex + 1][position.fileIndex + 2];
            attackedSquares.add(attackedSquare);
        }

        if (position.rankIndex - 2 >= 0 && position.fileIndex - 1 >= 0) {
            attackedSquare = ChessGame.BOARD[position.rankIndex - 2][position.fileIndex - 1];
            attackedSquares.add(attackedSquare);
        }

        if (position.rankIndex - 1 >= 0 && position.fileIndex - 2 >= 0) {
            attackedSquare = ChessGame.BOARD[position.rankIndex - 1][position.fileIndex - 2];
            attackedSquares.add(attackedSquare);
        }

        if (position.rankIndex + 2 < 8 && position.fileIndex - 1 >= 0) {
            attackedSquare = ChessGame.BOARD[position.rankIndex + 2][position.fileIndex - 1];
            attackedSquares.add(attackedSquare);
        }

        if (position.rankIndex + 1 < 8 && position.fileIndex - 2 >= 0) {
            attackedSquare = ChessGame.BOARD[position.rankIndex + 1][position.fileIndex - 2];
            attackedSquares.add(attackedSquare);
        }

        if (position.rankIndex - 2 >= 0 && position.fileIndex + 1 < 8) {
            attackedSquare = ChessGame.BOARD[position.rankIndex - 2][position.fileIndex + 1];
            attackedSquares.add(attackedSquare);
        }

        if (position.rankIndex - 1 >= 0 && position.fileIndex + 2 < 8) {
            attackedSquare = ChessGame.BOARD[position.rankIndex - 1][position.fileIndex + 2];
            attackedSquares.add(attackedSquare);
        }
    }

}
