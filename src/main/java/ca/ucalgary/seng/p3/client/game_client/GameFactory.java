package ca.ucalgary.seng.p3.client.game_client;


//import ca.ucalgary.seng.p3.client.games.ChessGame;
//import ca.ucalgary.seng.p3.client.games.Connect4Game;
import ca.ucalgary.seng.p3.client.games.GameInterface;
//import ca.ucalgary.seng.p3.client.games.GoGame;
import ca.ucalgary.seng.p3.client.games.tictactoe.TicTacToeGame;

public class GameFactory {
    public static GameInterface createGame(String gameType) {
        return switch (gameType.toLowerCase()) {
//            case "chess" -> new ChessGame();
//            case "connect4" -> new Connect4Game();
            case "tictactoe" -> new TicTacToeGame("x");
//            case "go" -> new GoGame();
            default -> throw new IllegalArgumentException("Unknown game type: " + gameType);
        };
    }
}
