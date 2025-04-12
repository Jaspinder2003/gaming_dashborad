//package ca.ucalgary.seng.p3.client.games;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//public class Connect4Game implements GameInterface {
//    private JSONObject gameState;
//    private int playerOneTurns = 0;
//    private int playerTwoTurns = 0;
//
//    public Connect4Game() {
//        gameState = new JSONObject();
//        gameState.put("gameType", "Connect4");
//        // Initialize with an empty moves array.
//        gameState.put("moves", new JSONArray());
//    }
//
//    /**
//     * Updates the game state with the new move.
//     * Expected move properties: "column", "player", and optional "final"
//     */
//    @Override
//    public boolean updateGame(JSONObject move) {
//        JSONArray moves = new JSONArray();
//        moves.put(move);
//        gameState.put("moves", moves);
//        gameState.put("lastMove", move);
//
//        // For demonstration, assume "Red" is Player One.
//        String player = move.optString("player", "");
//        if (player.equalsIgnoreCase("red")) {
//            playerOneTurns++;
//        } else {
//            playerTwoTurns++;
//        }
//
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
//        // Dummy logic. Replace with real win-checking.
//        return playerOneTurns > playerTwoTurns ? "Red" : "Yellow";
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
//     * Expected format: "column player [final]"
//     * E.g., "3 Red final"
//     */
//    @Override
//    public JSONObject parseMove(String input) throws Exception {
//        String[] tokens = input.trim().split("\\s+");
//        if (tokens.length < 2) {
//            throw new Exception("Expected format: <column> <player> [final]");
//        }
//        int column;
//        try {
//            column = Integer.parseInt(tokens[0]);
//        } catch (NumberFormatException e) {
//            throw new Exception("Column must be an integer");
//        }
//        String player = tokens[1];
//        JSONObject move = new JSONObject();
//        move.put("column", column);
//        move.put("player", player);
//        if (tokens.length >= 3 && tokens[2].equalsIgnoreCase("final")) {
//            move.put("final", true);
//        }
//        return move;
//    }
//}
