package Leaderboard_and_Matchmaking_Classes;

import org.junit.Test;
import static org.junit.Assert.*;

public class GameStatsTest {

    @Test
    public void testConstructorAndGetters() {
        GameStats stats = new GameStats(10, 7, 1200, 5);

        assertEquals(10, stats.getGamesPlayed());
        assertEquals(7, stats.getGamesWon());
        assertEquals(1200, stats.getELO());
        assertEquals(5, stats.getRank());
        assertEquals(70.0, stats.getWinRate(), 0.01);
    }

    @Test
    public void testAddWin() {
        GameStats stats = new GameStats(4, 2, 1100, 10);
        stats.addWin();

        assertEquals(5, stats.getGamesPlayed());
        assertEquals(3, stats.getGamesWon());
        assertEquals(60.0, stats.getWinRate(), 0.01);
    }

    @Test
    public void testAddLoss() {
        GameStats stats = new GameStats(4, 2, 1100, 10);
        stats.addLoss();

        assertEquals(5, stats.getGamesPlayed());
        assertEquals(2, stats.getGamesWon());
        assertEquals(40.0, stats.getWinRate(), 0.01);
    }

    @Test
    public void testSetELO() {
        GameStats stats = new GameStats(4, 2, 1100, 10);
        stats.setELO(1350);

        assertEquals(1350, stats.getELO());
    }
}
