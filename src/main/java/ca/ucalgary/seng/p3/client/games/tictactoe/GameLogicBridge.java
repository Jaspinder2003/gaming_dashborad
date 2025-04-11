package ca.ucalgary.seng.p3.client.games.tictactoe;


import ca.ucalgary.seng.p3.client.ClientNetworkManager;
import ca.ucalgary.seng.p3.client.games.GameInterface;
import ca.ucalgary.seng.p3.client.games.GeneralPlayer;
import org.json.JSONObject;

/**
 * GameLogicBridge connects GameRunnerGui with the networking and GUI layer.
 * It implements GameInterface and manages two players who send/receive moves.
 */
public class GameLogicBridge implements GameInterface {

    private final PlayerProxy playerOne;
    private final PlayerProxy playerTwo;
    private int playerOneTurns = 0;
    private int playerTwoTurns = 0;
    private int winner = 0; // 0 = ongoing, 1 = player1 wins, 2 = player2 wins

    /**
     * Initializes the GameLogicBridge with both players.
     */
    public GameLogicBridge() {
        this.playerOne = new PlayerProxy(1);
        this.playerTwo = new PlayerProxy(2);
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

    /**
     * Internal proxy class for each player.
     * Responsible for updating the game state and forwarding network/GUI commands.
     */
    private class PlayerProxy implements GeneralPlayer {

        private final int playerNumber; // 1 or 2
        private ClientNetworkManager network;
        private GameController<?> gui;
        private GameRunnerGui runner;
        private String marker;

        public PlayerProxy(int playerNumber) {
            this.playerNumber = playerNumber;
            this.marker = (playerNumber == 1) ? "x" : "o";
            this.runner = new GameRunnerGui(marker);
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

            boolean applied = runner.makeMove(space);
            if (applied) {
                if (playerNumber == 1) playerOneTurns++;
                else playerTwoTurns++;

                if (runner.isGameOver()) {
                    String winMarker = runner.getWinnerMarker();
                    if (winMarker != null) {
                        winner = winMarker.equals("x") ? 1 : 2;
                    }
                }

                // Notify GUI to refresh
                if (gui != null) {
                    gui.updateGUI(runner.getBoard()); // Assumes GUI uses getBoard() to render
                }

                return runner.isGameOver();
            }

            return false;
        }
    }
}
