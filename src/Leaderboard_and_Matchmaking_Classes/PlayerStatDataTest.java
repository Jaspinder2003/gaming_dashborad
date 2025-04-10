package Leaderboard_and_Matchmaking_Classes;

import org.junit.Test;
import java.util.ArrayList;
import java.util.HashMap;
import static org.junit.Assert.*;

public class PlayerStatDataTest {

    /**
     * Tests PlayerStatData and the objects it has
     */
    @Test
    public void testPlayerStatData() {

        GameStats chessTest = new GameStats(10, 5, 100, 32);
        MatchData matchTest = new MatchData("Player1", "Player2", "chess", "Player1 wins", 25);
        List<MatchData> matchListTest = new List<MatchData>();
        matchListTest.addFirst(matchTest);
        Map<String, GameStats> gamesPlayed = new HashMap<String, GameStats>();
        gamesPlayed.add("chess", chessTest);

        // Test constructor

        PlayerStatData playerStatTests = new PlayerStatData(10, 5, gamesPlayed, matchListTest);

        // Test the counters for games played and games won

        playerStatTests.addWin("chess");
        playerStatTests.addLoss("chess");
        assertEquals(6, playerStatTests.getGameStats("chess").getGamesWon());
        assertEquals(6, playerStatTests.getOverallGamesWon());
        assertEquals(12, playerStatTests.getOverallGamesPlayed());
        assertEquals(50.0, playerStatTests.getOverallWinRate());



        // Test the match history and adding to it

        playerStatTests.addMatch("Player1", "Player2", "chess", "Player2 wins", 20);
        List<MatchData> matchListTwo = new List<MatchData>();
        matchTest1 = new MatchData("Player1", "Player2", "chess", "Player1 wins", 25);
        matchTest2 = new MatchData("Player1", "Player2", "chess", "Player2 wins", 20);
        matchListTwo.addFirst(matchTest1);
        matchListTwo.addFirst(matchTest2);
        assertEquals(matchListTwo, playerStatTests.getMatchHistory());

        // Test the other game specific stat retrievals

        GameStats chessData = new GameStats(100, 25, 381, 32);
        GameStats tictactoeData = new GameStats(20, 2, 200, 99);
        GameStats connect4Data = new GameStats(3, 2, 40, 180);
        GameStats goData = new GameStats(309, 200, 150, 140);
        Map<String, GameStats> allGamesPlayed = new hashMap<String, GameStats>();
        allGamesPlayed.add("chess", chessData);
        allGamesPlayed.add("tictactoe", tictactoeData);
        allGamesPlayed.add("connect4", connect4Data);
        allGamesPlayed.add("go", goData);
        PlayerStatData playerStatTest = new PlayerStatData(432, 229, allGamesPlayed, matchListTest);

        assertEquals(playerStatTest.getChessStats(), chessData);
        assertEquals(playerStatTest.getGoStats(), goData);
        assertEquals(playerStatTest.getConnect4Stats(), connect4Data);
        assertEquals(playerStatTest.getTictactoeStats(), tictactoeData);
    }

}