package authentication;

import Leaderboard_and_Matchmaking_Classes.MatchData;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class Match_Historytests {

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
    public void getMatchHistorytest(){
        Match_History history1 = new Match_History("player1");
        List<MatchData> expectedMatches = new ArrayList<>();

        expectedMatches.add(new MatchData("player1", "player2", "chess", "Win", 35));
        expectedMatches.add(new MatchData("player1", "player3", "chess", "Loss", 28));
        expectedMatches.add(new MatchData("player1", "player4", "connect4", "Win", 42));

        List<MatchData> actualMatches = history1.getMatchHistory();

        // Optional: Convert to strings or override equals in MatchData
        assertEquals(expectedMatches.size(), actualMatches.size());

        for (int i = 0; i < expectedMatches.size(); i++) {
            MatchData expected = expectedMatches.get(i);
            MatchData actual = actualMatches.get(i);

            assertEquals(expected.getPlayerUsername(), actual.getPlayerUsername());
            assertEquals(expected.getOpponentUsername(), actual.getOpponentUsername());
            assertEquals(expected.getGameType(), actual.getGameType());
            assertEquals(expected.getOutcome(), actual.getOutcome());
            assertEquals(expected.getTurns(), actual.getTurns());
        }
    }
}
