package ca.ucalgary.seng.p3.client.gamelogic.tictactoe;

import ca.ucalgary.seng.p3.client.gamelogic.GameInterface;
import ca.ucalgary.seng.p3.client.gamelogic.go.GoGamePlayer;

/** For testing GameClient. Not actual implementation. */
public class TicTacToeGame implements GameInterface {
    TicTacToePlayer playerOne;
    TicTacToePlayer playerTwo;
    boolean gameOver;
    int winner;
    private int playerOneTurns;
    private int playerTwoTurns;

    @Override
    public GoGamePlayer getPlayerOne() {
        return playerOne;
    }

    @Override
    public GoGamePlayer getPlayerTwo() {
        return playerTwo;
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