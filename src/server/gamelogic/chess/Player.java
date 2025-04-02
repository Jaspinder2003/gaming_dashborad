package server.gamelogic.chess;

import commonfiles.commands.chess.ChessCommand;
import commonfiles.commands.chess.GUI_to_GameLogic.Click;
import commonfiles.commands.chess.GUI_to_GameLogic.PromotionSelection;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class Player {
    ChessGame game;
    boolean playsForWhite;
    Player opponent;
    King king;
    Rook kingSideRook;
    Rook queenSideRook;
    List<Piece> pieces;
    List<Piece> capturedPieces;
    int materialAdvantage;
    Piece selection;
    boolean promotingPawn;
    Square clickedSquare;
    Piece clickedPiece;
    boolean hasMoved;

    public Player(ChessGame game, boolean playsForWhite) {
        this.game = game;
        this.playsForWhite = playsForWhite;
        pieces = new ArrayList<>();
        initializePieces();
        capturedPieces = new ArrayList<>();
        materialAdvantage = 0;
    }

    public void processInput(ChessCommand input) {
        if (game.activePlayer == this) {
            if (input instanceof Click c) {
                if (!promotingPawn) enactClick((c.squareName));
                // else deal with invalid input
            } else if (input instanceof PromotionSelection ps) {
                if (promotingPawn) promotePawn(ps.pieceType);
                // else deal with invalid input
            }
            // else deal with invalid input
        }
    }

    private void enactClick(String squareName) {
        clickedSquare = ChessGame.NAME_TO_SQUARE.get(squareName);
        clickedPiece = game.boardLayout.get(clickedSquare);

        if (selection != null && selection.moveOptions.contains(clickedSquare)) {
            if (selection instanceof Pawn && clickedSquare.rankIndex == 7) promotingPawn = true;
            // Return instruction prompting for piece type selection for pawn promotion
            else move();
        }
        else if (clickedPiece != null && clickedPiece.player == this) select();
        else deselect();
    }

    private void move() {
        Square destination = clickedSquare;
        Piece capturedPiece = clickedPiece;
        Piece movedPiece = selection;
        selection = null;
        king.attacker = null;

        if (capturedPiece != null) {
            capturedPieces.add(capturedPiece);
            materialAdvantage += capturedPiece.value;
            opponent.materialAdvantage -= capturedPiece.value;
            if (capturedPiece == kingSideRook) kingSideRook.captured = true;
            else if (capturedPiece == queenSideRook) queenSideRook.captured = true;
        }

        game.boardLayout.remove(movedPiece.position);
        game.boardLayout.put(destination, movedPiece);
        movedPiece.position = destination;

        if (movedPiece == king && !king.hasMoved) {
            if (destination == kingSideRook.kingCastleDest) {
                game.boardLayout.remove(kingSideRook.position);
                game.boardLayout.put(kingSideRook.castleDest, kingSideRook);
                kingSideRook.position = kingSideRook.castleDest;
                kingSideRook.hasMoved = true;
            }
            if (destination == queenSideRook.kingCastleDest) {
                game.boardLayout.remove(queenSideRook.position);
                game.boardLayout.put(queenSideRook.castleDest, queenSideRook);
                queenSideRook.position = queenSideRook.castleDest;
                queenSideRook.hasMoved = true;
            }
            king.hasMoved = true;
        }

        if (movedPiece instanceof Rook r) {
            if (!r.hasMoved) r.hasMoved = true;
        }

        if (hasMoved) {
            updateAttackedSquares(movedPiece);
            opponent.updateMoveOptions();

            if (opponent.hasMoveOptions()) game.activePlayer = opponent;
            else {
                if (opponent.king.attacker != null) {
                    // Checkmate
                } else {
                    // Draw
                }
                game.activePlayer = null;
            }
        } else {
            hasMoved = true;
            if (opponent.hasMoved) opponent.updateMoveOptions();
            game.activePlayer = opponent;
        }
    }

    private void select() {
        this.selection = clickedPiece;
        // Create select instruction
        // Return select instruction for sending through socket that represents player's connection
    }

    private void deselect() {
        selection = null;
        // Create deselect instruction
        // Return deselect instruction for sending through socket that represents player's connection
    }

    private void promotePawn(char pieceType) {
        Class<? extends Piece> type = ChessGame.SYMBOL_TO_PIECE.get(pieceType);
        if ((type == Queen.class) || (type == Rook.class) || (type == Knight.class) || (type == Bishop.class)) {
            try {
                Piece newPiece = type.getDeclaredConstructor(Player.class, Square.class).newInstance(this, selection.position);
                pieces.remove(selection);
                pieces.add(newPiece);
                selection = newPiece;

                move();
                promotingPawn = false;
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
                e.printStackTrace();
            }
        }
        // else handle invalid pieceType
    }

    protected void updateAttackedSquares(Piece movedPiece) {
        List<Square> attackedSquares = opponent.king.opponentAttackedSquares;
        attackedSquares.clear();

        for (Piece piece : opponent.pieces) piece.pinLine = null;

        for (Piece piece : pieces) {
            if (piece instanceof PinnerPiece || piece == movedPiece) piece.updateAttackedSquares();

            for (Square square : piece.attackedSquares) {
                if (!attackedSquares.contains(square)) attackedSquares.add(square);
            }
        }
    }

    protected void updateMoveOptions() {
        for (Piece piece : pieces) piece.updateMoveOptions();
    }

    protected boolean hasMoveOptions() {
        for (Piece piece : pieces) {
            if (!piece.moveOptions.isEmpty()) return true;
        }
        return false;
    }

    public void initializePieces() {
        pieces.add(new King(this));
        pieces.add(new Queen(this));
        pieces.add(new Bishop(this, true));
        pieces.add(new Bishop(this, false));
        pieces.add(new Knight(this, true));
        pieces.add(new Knight(this, false));
        pieces.add(new Rook(this, true));
        pieces.add(new Rook(this, false));
        pieces.add(new Pawn(this,1));
        pieces.add(new Pawn(this,2));
        pieces.add(new Pawn(this,3));
        pieces.add(new Pawn(this,4));
        pieces.add(new Pawn(this,5));
        pieces.add(new Pawn(this,6));
        pieces.add(new Pawn(this,7));
        pieces.add(new Pawn(this,8));
    }

}
