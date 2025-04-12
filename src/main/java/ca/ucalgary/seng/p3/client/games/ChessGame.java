//package ca.ucalgary.seng.p3.client.games;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//public class ChessGame implements GameInterface {
//    private JSONObject gameState;
//    private int playerOneTurns = 0;
//    private int playerTwoTurns = 0;
//
//    public ChessGame() {
//        gameState = new JSONObject();
//        gameState.put("gameType", "Chess");
//        // Initialize with an empty moves array.
//        gameState.put("moves", new JSONArray());
//    }
//
//    /**
//     * Updates the game state with the given move.
//     * If the move contains "final": true, the game is over.
//     */
//    @Override
//    public boolean updateGame(JSONObject move) {
//        // Clear previous moves and store only this move.
//        JSONArray moves = new JSONArray();
//        moves.put(move);
//        gameState.put("moves", moves);
//        gameState.put("lastMove", move);
//
//        // Update turn counts.
//        // Assume "White" is player one.
//        String player = move.optString("player", "");
//        if (player.equalsIgnoreCase("white")) {
//            playerOneTurns++;
//        } else {
//            playerTwoTurns++;
//        }
//
//        // Return true if this move marks the end of the game.
//        return move.optBoolean("final", false);
//    }
//
//    @Override
//    public JSONObject getGameState() {
//        return gameState;
//    }
//
//    @Override
//    public String getWinner() {
//        // Dummy logic: for demonstration, return the player with more turns.
//        // Replace with your actual game-winning logic.
//        return playerOneTurns > playerTwoTurns ? "White" : "Black";
//    }
//
//    @Override
//    public int getPlayerOneTurns() {
//        return playerOneTurns;
//    }
//
//    @Override
//    public int getPlayerTwoTurns() {
//        return playerTwoTurns;
//    }
//
//    /**
//     * Parses input into a move JSONObject.
//     * Expected format: "piece from to player [final]"
//     * E.g., "Pawn e2 e4 White final"
//     */
//    @Override
//    public JSONObject parseMove(String input) throws Exception {
//        String[] tokens = input.trim().split("\\s+");
//        if (tokens.length < 4) {
//            throw new Exception("Expected format: <piece> <from> <to> <player> [final]");
//        }
//        String piece = tokens[0];
//        String from = tokens[1];
//        String to = tokens[2];
//        String player = tokens[3];
//        JSONObject move = new JSONObject();
//        move.put("piece", piece);
//        move.put("from", from);
//        move.put("to", to);
//        move.put("player", player);
//        if (tokens.length >= 5 && tokens[4].equalsIgnoreCase("final")) {
//            move.put("final", true);
//        }
//        return move;
//    }
//}
