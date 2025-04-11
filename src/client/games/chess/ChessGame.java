package client.games.chess;

import client.games.GameInterface;

/** For testing GameClient. Not actual implementation. */
public class ChessGame implements GameInterface {
    ChessPlayer whitePlayer;
    ChessPlayer blackPlayer;
    boolean gameOver;
    int winner;
    private int playerOneTurns;
    private int playerTwoTurns;

    @Override
    public ChessPlayer getPlayerOne() {
        return whitePlayer;
    }

    @Override
    public ChessPlayer getPlayerTwo() {
        return blackPlayer;
    }

    @Override
    public int getWinner() {
        return winner;
    }

    @Override
    public int getPlayerOneTurns() {
        return playerOneTurns;
    }

    @Override
    public int getPlayerTwoTurns() {
        return playerTwoTurns;
    }
}
