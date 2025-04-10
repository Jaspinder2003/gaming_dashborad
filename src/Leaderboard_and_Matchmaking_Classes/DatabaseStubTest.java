package Leaderboard_and_Matchmaking_Classes;

import org.junit.*;
import java.io.*;
import java.util.*;

import static org.junit.Assert.*;

public class DatabaseStubTest {

    private static final String TEST_FILE = "test_stats.csv";

    @Before
    public void setUp() throws IOException {
        // Set up a test CSV file with dummy data
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TEST_FILE))) {
            writer.write("alice,4,2,1200,1,0,0,0,4,0,0,0,4,0,0,0,4,bob,chess,win,30\n");
        }

        // Temporarily override the actual file name
        replaceFileNameInStub(TEST_FILE);
    }

    @After
    public void tearDown() {
        // Delete the test file after each test
        new File(TEST_FILE).delete();
    }

    @Test
    public void testGetPlayerStatData() throws IOException {
        PlayerStatData data = DatabaseStub.getPlayerStatData("alice");
        assertEquals(4, data.getGameStats("chess").getGamesPlayed());
        assertEquals(2, data.getGameStats("chess").getGamesWon());
        assertEquals(1200, data.getGameStats("chess").getELO());
    }

    @Test
    public void testUpdateStats() throws IOException {
        PlayerStatData data = DatabaseStub.getPlayerStatData("alice");
        data.getGameStats("chess").addWin(); // 5 games played, 3 wins
        DatabaseStub.updateStats("alice", data);

        PlayerStatData updated = DatabaseStub.getPlayerStatData("alice");
        assertEquals(5, updated.getGameStats("chess").getGamesPlayed());
        assertEquals(3, updated.getGameStats("chess").getGamesWon());
    }

    // Helper to swap the FILE_NAME in the stub
    private void replaceFileNameInStub(String fileName) {
        try {
            java.lang.reflect.Field field = DatabaseStub.class.getDeclaredField("FILE_NAME");
            field.setAccessible(true);
            field.set(null, fileName);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set test file name.", e);
        }
    }
}
