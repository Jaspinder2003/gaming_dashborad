package Leaderboard_and_Matchmaking_Classes;

import org.junit.Before;
import org.junit.Test;
import java.io.IOException;
import java.util.*;
import static org.junit.Assert.*;

public class LeaderboardTest {

    @Before
    public void setUp() {
        // Clear previous mock data if needed
        DatabaseStub.clearMockData();
    }

    @Test
    public void testGetLeaderboardSortedCorrectly() throws IOException {
        // Mock leaderboard with unordered scores
        List<String> ids = new ArrayList<>(Arrays.asList("user1", "user2", "user3"));
        List<Integer> scores = new ArrayList<>(Arrays.asList(1200, 1400, 1000));
        LeaderboardData leaderboard = new LeaderboardData(ids, scores);

        // Inject mock leaderboard into the stub
        DatabaseStub.setMockLeaderboard("chess", leaderboard);

        LeaderboardData result = Leaderboard.getLeaderboard("chess");

        List<String> expectedIds = Arrays.asList("user2", "user1", "user3");
        List<Integer> expectedScores = Arrays.asList(1400, 1200, 1000);

        assertEquals(expectedIds, result.getPlayerIds());
        assertEquals(expectedScores, result.getPlayerScores());
    }

    @Test
    public void testUpdateRankingsSortsAndSaves() throws IOException {
        List<String> ids = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<Integer> scores = new ArrayList<>(Arrays.asList(100, 300, 200));
        LeaderboardData leaderboard = new LeaderboardData(ids, scores);

        DatabaseStub.setMockLeaderboard("puzzle", leaderboard);
        Leaderboard.updateRankings("puzzle");

        LeaderboardData updated = DatabaseStub.getUpdatedLeaderboard("puzzle");

        assertEquals(Arrays.asList("b", "c", "a"), updated.getPlayerIds());
        assertEquals(Arrays.asList(300, 200, 100), updated.getPlayerScores());
    }

    @Test
    public void testLastPositionReturnsCorrectValue() throws IOException {
        List<String> ids = new ArrayList<>(Arrays.asList("x", "y"));
        List<Integer> scores = new ArrayList<>(Arrays.asList(1100, 900));
        LeaderboardData leaderboard = new LeaderboardData(ids, scores);

        DatabaseStub.setMockLeaderboard("checkers", leaderboard);

        int last = Leaderboard.lastPosition("checkers");
        assertEquals(3, last); // 2 players + 1
    }
}
