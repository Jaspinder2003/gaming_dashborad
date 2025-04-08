package authentication;

import Leaderboard_and_Matchmaking_Classes.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Match_History {
    private String username;

    public Match_History(String username) {
        this.username = username;
    }

    // Static method for direct access from other classes
    public static List<MatchData> getMatchHistory(String username) {
        try {
            PlayerStatData playerStatData = PlayerStats.getPlayersStats(username);
            return playerStatData.getMatchHistory();
        } catch (IOException e) {
            System.err.println("Error retrieving match history: " + e.getMessage());
            return new ArrayList<>(); // Return empty list on error
        }
    }

    // Instance method for use with existing Match_History objects
    public List<MatchData> getMatchHistory() {
        return getMatchHistory(this.username);
    }

    public void viewMatchHistory() {
        try {
            List<MatchData> matches = getMatchHistory(username);
            if (matches.isEmpty()) {
                System.out.println("No match history available for " + username);
                return;
            }

            System.out.println("Match History for " + username + ":");
            for (MatchData match : matches) {
                System.out.println(match.getGameType()+","+match.getOutcome()+","+match.getPlayerUsername()+","+match.getOpponentUsername()+","+match.getTurns());
            }
            System.out.println("\n");
        } catch (Exception e) {
            System.err.println("Error displaying match history: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        // 1. Create example match history for Alice


        // 5. Test Match_History retrieval and display
        Match_History history1 = new Match_History("player1");
        Match_History history2 = new Match_History("player2");
        Match_History history3 = new Match_History("player3");
        Match_History history4 = new Match_History("player4");
        Match_History history5 = new Match_History("player5");
        history1.viewMatchHistory();
        history2.viewMatchHistory();
        history3.viewMatchHistory();
        history4.viewMatchHistory();
        history5.viewMatchHistory();
    }

}