package ca.ucalgary.seng.p3.client.games.tictactoe;
import org.json.JSONObject;
import ca.ucalgary.seng.p3.client.games.GameInterface;

/**
 * GameLogicBridge implements GameInterface and manages all networking-related
 * logic for Tic Tac Toe: encoding local moves, decoding received moves, and
 * applying them to the actual game instance.
 */
public class GameLogicBridge implements GameInterface {

    private final GameRunnerGui gui;     // Game logic owner
    private Integer pendingMoveSpace;    // Most recently received move
    private int playerOneTurns = 0;
    private int playerTwoTurns = 0;

    private final String localMarker;

    public GameLogicBridge(String localMarker) {
        this.localMarker = localMarker;
        this.gui = new GameRunnerGui(localMarker);
    }

    // --------- Networking Bridge Methods -----------

    /**
     * Converts a board space into a JSON move.
     */
    public JSONObject createMoveJson(int space, String marker) {
        int row = (space - 1) / 3;
        int col = (space - 1) % 3;

        JSONObject move = new JSONObject();
        move.put("row", row);
        move.put("col", col);
        move.put("player", marker);
        return move;
    }

    /**
     * Receives a JSON move and stores it as a space index to apply later.
     */
    public void receiveMoveJson(JSONObject moveJson) {
        int row = moveJson.getInt("row");
        int col = moveJson.getInt("col");
        this.pendingMoveSpace = row * 3 + col + 1;
    }

    /**
     * Checks if there's a remote move waiting to be applied.
     */
    public boolean hasPendingMove() {
        return pendingMoveSpace != null;
    }

    /**
     * Gets and clears the pending move.
     */
    public Integer getPendingMoveSpace() {
        Integer space = this.pendingMoveSpace;
        this.pendingMoveSpace = null;
        return space;
    }

    // -------- GameInterface Methods -----------

    @Override
    public boolean updateGame(JSONObject move) {
        receiveMoveJson(move);
        if (hasPendingMove()) {
            int space = getPendingMoveSpace();
            gui.makeMove(space);

            String player = move.optString("player", "");
            if (player.equalsIgnoreCase("x")) playerOneTurns++;
            if (player.equalsIgnoreCase("o")) playerTwoTurns++;
        }

        return gui.isGameOver();
    }

    @Override
    public JSONObject getGameState() {
        return createMoveJson(-1, gui.getCurrentPlayerMarker()); // dummy move for marker sync
    }

    @Override
    public String getWinner() {
        return gui.getWinnerMarker();
    }

    @Override
    public int getPlayerOneTurns() {
        return playerOneTurns;
    }

    @Override
    public int getPlayerTwoTurns() {
        return playerTwoTurns;
    }

    @Override
    public JSONObject parseMove(String input) throws Exception {
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length < 3) throw new Exception("Expected format: <row> <col> <player>");

        int row = Integer.parseInt(tokens[0]);
        int col = Integer.parseInt(tokens[1]);
        String player = tokens[2];

        JSONObject move = new JSONObject();
        move.put("row", row);
        move.put("col", col);
        move.put("player", player);

        if (tokens.length > 3 && tokens[3].equalsIgnoreCase("final")) {
            move.put("final", true);
        }

        return move;
    }

    // Expose GUI logic if needed
    public GameRunnerGui getGui() {
        return gui;
    }
}
