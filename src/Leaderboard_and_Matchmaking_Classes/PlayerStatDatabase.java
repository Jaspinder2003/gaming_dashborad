package Leaderboard_and_Matchmaking_Classes;
import java.io.*;
import java.util.*;
import java.util.HashMap;

/**
 * This class is a stub for the database.
 * The stub database will hold the data in a csv file in the following format
 *         | games stats for chess         | game stats for connect 4       | game stats for go             | game stats for tic-tac-toe    |match history
 * username,games_played,games_won,elo,rank,games_played,games_won, elo,rank,games_played,games_won elo,rank,games_played,games_won,elo,rank,opponent_username,game_outcome,total_turns,...(continues for as many games as they played)
 * number of strings (17 + 3 per match)
 */
public class PlayerStatDatabase {

    private static final String FILE_NAME = "stats.csv";

    /**
     * reads the stats.csv file and puts each line into a list of arrays of strings with each of the arrays of strings
     * holding a players stats as outlined above
     *
     * this is used when updating and getting a players stats
     * @return List<String[]>
     * @throws IOException
     */
    private static List<String[]> loadStats() throws IOException {
        List<String[]> stats = new ArrayList<>();
        File file = new File(FILE_NAME);

        // If the file doesn't exist, create an empty one
        if (!file.exists()) {
            file.createNewFile();
            return stats;
        }

        // Read each line from the file and split by commas
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 17) {
                    // adds each part seperated by a comma as an array of string to the total list of all the players stats
                    stats.add(parts);
                }
            }
        }

        return stats;
    }

    /**
     *  takes a list of arrays of strings and puts them into the csv file
     *  each array of strings will be a different line with commas between each string
     *  used in the updateStats method
     * @param stats
     * @throws IOException
     */
    private static void saveStats(List<String[]> stats) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (String[] stat : stats) {
                writer.write(String.join(",", stat) + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    /**
     * reads the csv file if there is a player with the username returns that players stats in the form of the object Player stat data
     * used when viewing or updating player stats
     * @param userName
     * @return PlayerStatData
     * @throws IOException
     */
    public static PlayerStatData getPlayerStatData(String userName) throws IOException {
        List<String[]> stats = loadStats();
        for (String[] stat : stats) {
            if (stat[0].equals(userName)) {
                // generates the match history
                List<MatchData> matchHistory = new ArrayList<>();
                for (int i = stat.length - 1; i < 17; i -= 3){
                    matchHistory.add(new MatchData(stat[0], stat[i], stat[i-1], Integer.parseInt(stat[i-2])));
                }
                int gamesPlayed = (Integer.parseInt(stat[1]) + Integer.parseInt(stat[5]) + Integer.parseInt(stat[9]) + Integer.parseInt(stat[13]));
                int gamesWon = (Integer.parseInt(stat[2]) + Integer.parseInt(stat[6]) + Integer.parseInt(stat[10]) + Integer.parseInt(stat[14]));
                // makes the hash map that contains all the stats for each game
                Map<String, GameStats> statsPerGame = new HashMap<>();
                statsPerGame.put("chess", new GameStats(Integer.parseInt(stat[1]),Integer.parseInt(stat[2]), Integer.parseInt(stat[3]), Integer.parseInt(stat[4])));
                statsPerGame.put("connect4", new GameStats(Integer.parseInt(stat[5]),Integer.parseInt(stat[6]), Integer.parseInt(stat[7]), Integer.parseInt(stat[8])));
                statsPerGame.put("go", new GameStats(Integer.parseInt(stat[9]),Integer.parseInt(stat[10]), Integer.parseInt(stat[11]), Integer.parseInt(stat[12])));
                statsPerGame.put("tictactoe", new GameStats(Integer.parseInt(stat[13]),Integer.parseInt(stat[14]), Integer.parseInt(stat[15]), Integer.parseInt(stat[16])));
                return new PlayerStatData(gamesPlayed, gamesWon, statsPerGame, matchHistory);
            }
        }
        throw new IllegalArgumentException("No stats found for player " + userName);
    }

    /**
     * Takes a username and a that players stats and if the username is in the csv file it replaces that players stats with the players stats in the param
     * used when updating a players stats after a game
     * @param username
     * @param playerStatData
     * @throws IOException
     */
    public static void updateStats(String username, PlayerStatData playerStatData) throws IOException {
        List<String[]> stats = loadStats();
        for (String[] stat : stats) {
            if (stat[0].equals(username)) {
                // adds updated chess data to the list
                GameStats chessStats = playerStatData.getGameStats("chess");
                stat[1] = String.valueOf(chessStats.getGamesPlayed());
                stat[2] = String.valueOf(chessStats.getGamesWon());
                stat[3] = String.valueOf(chessStats.getELO());
                stat[4] = String.valueOf(chessStats.getRank());
                // adds updated connect 4 data to the list
                GameStats connect4Stats = playerStatData.getGameStats("connect4");
                stat[5] = String.valueOf(connect4Stats.getGamesPlayed());
                stat[6] = String.valueOf(connect4Stats.getGamesWon());
                stat[7] = String.valueOf(connect4Stats.getELO());
                stat[8] = String.valueOf(connect4Stats.getRank());
                // adds updated go data to the list
                GameStats goStats = playerStatData.getGameStats("go");
                stat[9] = String.valueOf(goStats.getGamesPlayed());
                stat[10] = String.valueOf(goStats.getGamesWon());
                stat[11] = String.valueOf(goStats.getELO());
                stat[12] = String.valueOf(goStats.getRank());
                // adds updated tic-tac-toe to the list
                GameStats tictactoestats = playerStatData.getGameStats("tictactoe");
                stat[13] = String.valueOf(tictactoestats.getGamesPlayed());
                stat[14] = String.valueOf(tictactoestats.getGamesWon());
                stat[15] = String.valueOf(tictactoestats.getELO());
                stat[16] = String.valueOf(tictactoestats.getRank());
                //adds any matches the player had to the list
                int i = 17;
                List<MatchData> matchHistory = playerStatData.getMatchHistory();
                for (MatchData match : matchHistory) {
                    stat[i] = match.getOpponentUsername();
                    stat[i+1] = match.getOutcome();
                    stat[i+2] = String.valueOf(match.getTurns());
                    i += 3;
                }
            }
        }
        saveStats(stats);
    }


    /**
     * adds the stating stats for a new player to the csv file
     * should be called when making a new account in authentication
     * @param username
     * @param playerStats
     * @throws IOException
     */
    private static void saveNewStats(String username, PlayerStatData playerStats) throws IOException {
        // Open the file in append mode and write the account details
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            bw.write(username + ",0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0");
            bw.newLine(); // Move to the next line for the next entry
        }
    }


}
