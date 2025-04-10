public interface GeneralPlayer {
    void setNetwork(ClientNetworkManager network);

    /**
     * Updates the game state with the new move.
     * Returns true if this move ends the game.
     */
    boolean updateGame(JSONObject move);
}