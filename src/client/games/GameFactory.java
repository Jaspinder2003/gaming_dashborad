package client.games;

import client.games.chess.ChessGame;
import client.games.connect4.Connect4Game;
import client.games.go.GoGame;
import client.games.tictactoe.TicTacToeGame;

public class GameFactory {
    public static GameInterface createGame(String gameType) {
        return switch (gameType.toLowerCase()) {
            case "chess" -> new ChessGame();
            case "connect4" -> new Connect4Game();
            case "tictactoe" -> new TicTacToeGame();
            case "go" -> new GoGame();
            default -> throw new IllegalArgumentException("Unknown game type: " + gameType);
        };
    }
}
