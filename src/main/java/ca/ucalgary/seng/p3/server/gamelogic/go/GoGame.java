package ca.ucalgary.seng.p3.server.gamelogic.go;

import ca.ucalgary.seng.p3.server.gamelogic.GameInterface;
import ca.ucalgary.seng.p3.server.gamelogic.GeneralPlayer;
import ca.ucalgary.seng.p3.client.ClientNetworkManager;
import ca.ucalgary.seng.p3.client.controllers.GameController;
import org.json.JSONObject;

public class GoGame implements GameInterface {
    private GoGamePlayer playerOne;
    private GoGamePlayer playerTwo;
    private Board board;
    private int playerOneTurns;
    private int playerTwoTurns;

    public GoGame() {
        this.board = new Board();
        board.initialize(board);
        this.playerOne = new GoGamePlayer(this, false);
        this.playerTwo = new GoGamePlayer(this, true);
        playerOne.setOpponent(playerTwo);
        playerTwo.setOpponent(playerOne);
        this.playerOneTurns = 0;
        this.playerTwoTurns = 0;
    }

    @Override
    public GeneralPlayer getPlayerOne() {
        return playerOne;
    }

    @Override
    public GeneralPlayer getPlayerTwo() {
        return playerTwo;
    }

    @Override
    public int getWinner() {
        // 1 = black wins, 2 = white wins, otherwise 0 = no winner
        return board.getState() == 1 ? 1 : board.getState() == 2 ? 2 : 0;
    }

    @Override
    public int getPlayerOneTurns() {
        return playerOneTurns;
    }

    @Override
    public int getPlayerTwoTurns() {
        return playerTwoTurns;
    }

    public Board getBoard() {
        return board;
    }

    public void incrementTurns(boolean isWhite) {
        if (isWhite) {
            playerTwoTurns++;
        } else {
            playerOneTurns++;
        }
    }

    public void setNetworkForPlayers(ClientNetworkManager net1, ClientNetworkManager net2) {
        playerOne.setNetwork(net1);
        playerTwo.setNetwork(net2);
    }

    public void setGUIControllers(GameController<?> gui1, GameController<?> gui2) {
        playerOne.setGUI(gui1);
        playerTwo.setGUI(gui2);

    }

    public boolean playMove(JSONObject move, boolean isWhite) {
        boolean success = playMove(move, isWhite);
        if (!success) {
            System.out.println("Invalid place move");
        }
        int winner = getWinner();
        return winner != 0;
    }
}