package ca.ucalgary.seng.p3.client.games.tictactoe;

import org.json.JSONObject;

import java.util.List;

/**
 * GameLogicBridge serves as a connector between the core game logic (Game, Board, InputGui)
 * and external systems like GUI controllers or networking handlers.
 *
 * This class is designed to allow JSON-based communication with the game,
 * enabling multiplayer functionality over a network.
 */
public class GameLogicBridge {
    private final Game game;    // main game logic object
    private final InputGui input;   // Receives moves set from JSON or GUI clicks

    public GameLogicBridge(String localMarker) {
        Board board = new Board(3);
        this.input = new InputGui();

        Player player1, player2;
        if (localMarker.equalsIgnoreCase("x")) {
            player1 = new HumanPlayer(input, "x");
            player2 = new HumanPlayer(input, "o");
        } else {
            player1 = new HumanPlayer(input, "o");
            player2 = new HumanPlayer(input, "x");
        }

        this.game = new Game(board, player1, player2);
    }

    /**
     * Applies a move received in JSON format.
     * Called when a move is received from the network (Player 2 receiving Player 1's move).
     *
     * @param moveJson the move JSON (must contain "row" and "col")
     */
    public void applyMoveFromJson(JSONObject moveJson) {
        int row = moveJson.getInt("row");
        int col = moveJson.getInt("col");
        int space = row * 3 + col + 1;

        input.setSelectedMove(space); // feeds into InputGui
        game.takeTurn();              // triggers board update
    }

    /**
     * Packages the current state of the game into a JSON object.
     * Useful for sending game state to another player over the network.
     *
     * @return a JSONObject containing board, current player, gameOver, and winner info
     */
    public JSONObject getGameStateAsJson() {
        JSONObject json = new JSONObject();
        json.put("currentPlayer", game.getCurrentPlayer1().getMarker());
        json.put("gameOver", game.isGameOver());

        if (game.isGameOver()) {
            String winner = game.getWinner() != null ? game.getWinner().getMarker() : null;
            json.put("winner", winner != null ? winner : JSONObject.NULL);
        }

        String[][] board = new String[3][3];
        List<String> spaces = game.board.getSpaces();
        for (int i = 0; i < 9; i++) {
            board[i / 3][i % 3] = spaces.get(i);
        }
        json.put("board", board);
        return json;
    }
}
