package ca.ucalgary.seng.p3.client.games.tictactoe;



import ca.ucalgary.seng.p3.client.ClientNetworkManager;
import ca.ucalgary.seng.p3.client.controllers.GameController;
import ca.ucalgary.seng.p3.client.games.GameInterface;
import ca.ucalgary.seng.p3.client.games.GeneralPlayer;
import org.json.JSONObject;

import java.util.List;

/**
 * GameRunnerGui runs the real game and implements GameInterface to work
 * directly with the multiplayer client system.
 */
public class GameRunnerGui implements GameInterface {

    private final Game game;
    private final InputGui input;
    private final String localMarker;
    private final GeneralPlayer playerOne;
    private final GeneralPlayer playerTwo;

    private int playerOneTurns = 0;
    private int playerTwoTurns = 0;
    private int winner = 0;

    public GameRunnerGui(String localMarker) {
        this.localMarker = localMarker;
        this.input = new InputGui();
        Board board = new Board(3);

        Player[] players = new PlayerVsPlayer().createPlayers(input, localMarker);
        this.playerOne = new PlayerProxy(players[0], "x", 1);
        this.playerTwo = new PlayerProxy(players[1], "o", 2);

        this.game = new Game(board, players[0], players[1]);
    }

    // ==== GameInterface methods ====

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

    // ==== Local Gameplay Methods ====

    public boolean makeMove(int space) {
        if (game.board.isMoveAllowed(space)) {
            input.setSelectedMove(space);
            game.takeTurn();
            return true;
        }
        return false;
    }

    public String[][] getBoard() {
        List<String> flat = game.board.getSpaces();
        int size = (int) Math.sqrt(flat.size());
        String[][] grid = new String[size][size];
        for (int i = 0; i < flat.size(); i++) {
            grid[i / size][i % size] = flat.get(i);
        }
        return grid;
    }

    public String getCurrentPlayerMarker() {
        return game.getCurrentPlayer1().getMarker();
    }

    public boolean isGameOver() {
        return game.isGameOver();
    }

    public String getWinnerMarker() {
        return game.getWinner() != null ? game.getWinner().getMarker() : null;
    }

    // ==== Inner Class: Player Proxy ====

    private class PlayerProxy implements GeneralPlayer {
        private final Player internal;
        private final String marker;
        private final int playerNumber;
        private GameController<?> gui;
        private ClientNetworkManager network;

        public PlayerProxy(Player internal, String marker, int playerNumber) {
            this.internal = internal;
            this.marker = marker;
            this.playerNumber = playerNumber;
        }

        @Override
        public void setNetwork(ClientNetworkManager network) {
            this.network = network;
        }

        @Override
        public void setGUI(GameController<?> gui) {
            this.gui = gui;
        }

        @Override
        public boolean updateGame(JSONObject move) {
            int row = move.getInt("row");
            int col = move.getInt("col");
            int space = row * 3 + col + 1;

            boolean applied = makeMove(space);
            if (applied) {
                if (playerNumber == 1) playerOneTurns++;
                if (playerNumber == 2) playerTwoTurns++;

                if (isGameOver()) {
                    String win = getWinnerMarker();
                    winner = (win == null) ? 0 : win.equals("x") ? 1 : 2;
                }

                if (gui != null) {
                    gui.updateGUI();
                }
                return isGameOver();
            }
            return false;
        }
    }
}
