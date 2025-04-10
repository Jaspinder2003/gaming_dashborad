package ca.ucalgary.seng.p3.client.games.tictactoe;

import org.json.JSONObject;


/**
 * GameLogicBridge serves as a connector between the core game logic (Game, Board, InputGui)
 * and external systems like GUI controllers or networking handlers.
 *
 * This class is designed to allow JSON-based communication with the game,
 * enabling multiplayer functionality over a network.
 */
public class GameLogicBridge {
    private Integer pendingMoveSpace = null;  // Last received move (from opponent)

    /**
     * Converts a board space (1–9) into a move JSON object with row and column.
     *
     * @param space the board space clicked by the local player
     * @param marker the marker ("x" or "o") to include in the message
     * @return a JSONObject containing row, col, and player marker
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
     * Receives a move JSON from the opponent and converts it into a space number.
     * Stores it internally so GameRunnerGui can retrieve and play it.
     *
     * @param moveJson JSON object with "row" and "col" keys
     */
    public void receiveMoveJson(JSONObject moveJson) {
        int row = moveJson.getInt("row");
        int col = moveJson.getInt("col");
        this.pendingMoveSpace = row * 3 + col + 1;
    }

    /**
     * Returns the most recently received move space from the opponent,
     * and clears it after retrieval.
     *
     * @return the pending move space (1–9), or null if none
     */
    public Integer getPendingMoveSpace() {
        Integer move = this.pendingMoveSpace;
        this.pendingMoveSpace = null; // clear after reading
        return move;
    }

    /**
     * Checks whether a remote move has been received and is pending.
     *
     * @return true if a move is waiting to be applied, false otherwise
     */
    public boolean hasPendingMove() {
        return pendingMoveSpace != null;
    }
}