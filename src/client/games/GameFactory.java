package client.games;

import client.games.*;

public class GameFactory {
    public static GameInterface createGame(String gameType) {
        switch (gameType.toLowerCase()) {
            case "connect4":
                return new Connect4Game();
            case "tictactoe":
                return new TicTacToeGame();
            case "go":
                return new GoGame();
            case "chess":
                return new ChessGame();
            default:
                throw new IllegalArgumentException("Unknown game type: " + gameType);
        }
    }
}
