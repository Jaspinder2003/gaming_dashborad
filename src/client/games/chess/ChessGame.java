package client.games.chess;

import client.games.GameInterface;

/** For testing GameClient. Not actual implementation. */
public class ChessGame implements GameInterface {
    Player whitePlayer;
    Player blackPlayer;
    boolean gameOver;
    int winner;
    private int playerOneTurns;
    private int playerTwoTurns;

    @Override
    public Player getPlayerOne() {
        return whitePlayer;
    }

    @Override
    public Player getPlayerTwo() {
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
