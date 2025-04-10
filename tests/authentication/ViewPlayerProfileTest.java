package authentication;

import static org.junit.Assert.*;

import Leaderboard_and_Matchmaking_Classes.DatabaseStub;
import Leaderboard_and_Matchmaking_Classes.GameStats;
import Leaderboard_and_Matchmaking_Classes.LeaderboardData;
import Leaderboard_and_Matchmaking_Classes.PlayerStatData;
import org.junit.*;

import java.io.*;
import java.util.*;

public class ViewPlayerProfileTest {
    private static final String TEST_CSV = "stats.csv";

    @BeforeClass
    public static void setup() throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(TEST_CSV));

        bw.write("player1,10,7,1250,2,15,10,1400,2,5,2,800,4,20,15,1100,2,player2,chess,Win,35,player3,chess,Loss,28,player4,connect4,Win,42\n");
        bw.write("player2,8,5,1200,3,12,8,1350,3,7,3,850,2,15,10,1050,3,player1,chess,Loss,35,player5,go,Win,60,player6,tictactoe,Loss,15\n");
        bw.write("player3,15,9,1300,1,20,12,1450,1,10,4,900,3,25,18,1150,1,player1,chess,Win,28,player4,connect4,Loss,30,player7,go,Win,45\n");
        bw.write("player4,5,2,1100,5,8,3,1250,5,3,1,750,5,10,4,950,5,player3,connect4,Win,30,player8,tictactoe,Loss,12,player9,chess,Win,25\n");
        bw.write("player5,12,8,1150,4,18,10,1300,4,8,5,950,1,15,8,1000,4,player2,go,Loss,60,player10,connect4,Win,38,player11,chess,Loss,22\n");
        bw.write("newPlayer,0,0,0,6,0,0,0,6,0,0,0,6,0,0,0,6\n"); // Player with no matches
        bw.close();
    }


    @Test
    public void testGetPlayerStats_newPlayer() throws IOException {
        Map<String, Object> stats = ViewPlayerProfile.getPlayerStats("newPlayer");

        assertEquals("newPlayer", stats.get("username"));
        assertEquals(0, stats.get("overallGamesPlayed"));
        assertEquals(0, stats.get("overallGamesWon"));

        // Verify all game stats are initialized properly
        Map<String, Integer> chessStats = (Map<String, Integer>) stats.get("chessStats");
        assertEquals((Integer)0, chessStats.get("elo"));
        assertEquals((Integer)6, chessStats.get("rank"));

        Map<String, Integer> connect4Stats = (Map<String, Integer>) stats.get("connect4Stats");
        assertEquals((Integer)0, connect4Stats.get("elo"));
        assertEquals((Integer)6, connect4Stats.get("rank"));
    }

    @Test
    public void testGetMatchHistoryData_newPlayer() {
        List<String[]> history = ViewPlayerProfile.getMatchHistoryData("newPlayer");
        assertNotNull(history);

        // Should either be empty or contain exactly one "no matches" entry
        if (history.size() == 1) {
            assertEquals("no matches played", history.get(0)[0]);
        } else {
            assertEquals(0, history.size());
        }
    }

    @Test
    public void testGetFormattedMatchHistory_newPlayer() {
        String formatted = ViewPlayerProfile.getFormattedMatchHistory("newPlayer");
        assertNotNull(formatted);

        // Accept either "no matches played" or "No match history available"
        assertTrue("Should indicate no matches",
                formatted.contains("no matches played") ||
                        formatted.contains("No match history available"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPlayerStats_nonExistentPlayer() throws IOException {
        ViewPlayerProfile.getPlayerStats("nonExistentPlayer");
    }

    @Test
    public void testGetLeaderboardPositions_newPlayer() throws IOException {
        Map<String, Map<String, Integer>> positions = ViewPlayerProfile.getLeaderboardPositions("newPlayer");

        // Should be last in all leaderboards (rank 6)
        assertEquals((Integer)6, positions.get("chess").get("rank"));
        assertEquals((Integer)6, positions.get("connect4").get("rank"));
        assertEquals((Integer)6, positions.get("go").get("rank"));
        assertEquals((Integer)6, positions.get("tictactoe").get("rank"));
    }

    @Test
    public void testGetGameStats() throws IOException {
        PlayerStatData playerStats = DatabaseStub.getPlayerStatData("player1");
        GameStats chessStats = playerStats.getGameStats("chess");

        Map<String, Integer> stats = ViewPlayerProfile.getGameStats(chessStats);

        assertEquals((Integer)10, stats.get("gamesPlayed"));
        assertEquals((Integer)7, stats.get("gamesWon"));
        assertEquals((Integer)1250, stats.get("elo"));
        assertEquals((Integer)2, stats.get("rank"));
        assertEquals((Integer)70, stats.get("winRate")); // 70% win rate
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetLeaderboardPositions_nonExistentPlayer() throws IOException {
        ViewPlayerProfile.getLeaderboardPositions("none");
    }

    @Test
    public void testGetPlayerStats_player2() throws IOException {
        Map<String, Object> stats = ViewPlayerProfile.getPlayerStats("player2");

        assertEquals("player2", stats.get("username"));
        assertEquals(42, stats.get("overallGamesPlayed")); // 8+12+7+15
        assertEquals(26, stats.get("overallGamesWon"));    // 5+8+3+10

        // Verify tictactoe stats
        Map<String, Integer> tictactoeStats = (Map<String, Integer>) stats.get("tictactoeStats");
        assertEquals((Integer)1050, tictactoeStats.get("elo"));
        assertEquals((Integer)3, tictactoeStats.get("rank"));
    }

    @Test
    public void testGetMatchHistoryData_player3() {
        List<String[]> history = ViewPlayerProfile.getMatchHistoryData("player3");

        assertEquals(3, history.size());

        // Verify first match (against player1 in chess)
        String[] firstMatch = history.get(0);
        assertEquals("chess", firstMatch[0]);
        assertEquals("Win", firstMatch[1]);
        assertEquals("player3", firstMatch[2]);
        assertEquals("player1", firstMatch[3]);
        assertEquals("28", firstMatch[4]);
    }

    @Test
    public void testGetGameStatsTwo() throws IOException {
        // Get a known player's stats
        PlayerStatData playerStats = DatabaseStub.getPlayerStatData("player1");
        GameStats chessStats = playerStats.getGameStats("chess");

        // Test the helper method directly
        Map<String, Integer> stats = ViewPlayerProfile.getGameStats(chessStats);

        // Verify all fields are properly mapped
        assertEquals((Integer)10, stats.get("gamesPlayed"));
        assertEquals((Integer)7, stats.get("gamesWon"));
        assertEquals((Integer)1250, stats.get("elo"));
        assertEquals((Integer)2, stats.get("rank"));
        assertEquals((Integer)70, stats.get("winRate")); // 7 wins / 10 games = 70%

        // Test with a new player's empty stats
        GameStats emptyStats = new GameStats(0, 0, 0, 0);
        Map<String, Integer> emptyStatsMap = ViewPlayerProfile.getGameStats(emptyStats);

        assertEquals((Integer)0, emptyStatsMap.get("gamesPlayed"));
        assertEquals((Integer)0, emptyStatsMap.get("gamesWon"));
        assertEquals((Integer)0, emptyStatsMap.get("elo"));
        assertEquals((Integer)0, emptyStatsMap.get("rank"));
        assertEquals((Integer)0, emptyStatsMap.get("winRate"));

    }
    @Test
    public void testPrintGameStats() throws IOException {
        // Create test output stream to capture printed output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        // Create test game stats
        Map<String, Integer> testStats = new HashMap<>();
        testStats.put("gamesPlayed", 10);
        testStats.put("gamesWon", 7);
        testStats.put("elo", 1250);
        testStats.put("rank", 2);
        testStats.put("winRate", 70);

        // Call the method we want to test
        ViewPlayerProfile.printGameStats("TestGame", testStats);

        // Get the printed output
        String output = outContent.toString();

        // Verify all expected output is present
        assertTrue(output.contains("TestGame"));
        assertTrue(output.contains("Games Played: 10"));
        assertTrue(output.contains("Games Won: 7"));
        assertTrue(output.contains("Win Rate: 70.00%"));
        assertTrue(output.contains("ELO Rating: 1250"));
        assertTrue(output.contains("Rank: 2"));

        // Reset System.out
        System.setOut(System.out);
    }

}