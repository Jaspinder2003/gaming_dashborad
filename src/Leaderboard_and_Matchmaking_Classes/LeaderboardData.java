package Leaderboard_and_Matchmaking_Classes;

import java.util.ArrayList;
import java.util.List;

/**
 * This class represents the data structure for a specific game's leaderboard
 * Designed as a simple data container
 */
public class LeaderboardData {
    // Fields to store player IDs and scores
    private List<String> playerIds;
    private List<Integer> playerScores;

    /**
     * Constructor for LeaderboardData
     */
    public LeaderboardData() {
        this.playerIds = new ArrayList<>();
        this.playerScores = new ArrayList<>();
    }

    /**
     * Get the list of player IDs
     *
     * @return List of player IDs
     */
    public List<String> getPlayerIds() {
        return playerIds;
    }

    /**
     * Set the list of player IDs
     *
     * @param playerIds The new list of player IDs
     */
    public void setPlayerIds(List<String> playerIds) {
        this.playerIds = playerIds;
    }

    /**
     * Get the list of player scores
     *
     * @return List of player scores
     */
    public List<Integer> getPlayerScores() {
        return playerScores;
    }

    /**
     * Set the list of player scores
     *
     * @param playerScores The new list of player scores
     */
    public void setPlayerScores(List<Integer> playerScores) {
        this.playerScores = playerScores;
    }
}