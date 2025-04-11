package ca.ucalgary.seng.p3.client.game_client;

import ca.ucalgary.seng.p3.client.controllers.*;
import ca.ucalgary.seng.p3.client.gamelogic.GeneralPlayer;
import ca.ucalgary.seng.p3.client.gamelogic.chess.ChessPlayer;
import ca.ucalgary.seng.p3.client.gamelogic.connect4.Connect4Player;
import ca.ucalgary.seng.p3.client.gamelogic.go.GoPlayer;
import ca.ucalgary.seng.p3.client.gamelogic.tictactoe.TicTacToePlayer;

public class GameGuiFactory {
    public static GameController<?> createGUI(String gameType, GeneralPlayer player) {
        return switch (gameType.toLowerCase()) {
            case "chess" -> new ChessController((ChessPlayer) player);
            case "connect4" -> new Connect4Controller((Connect4Player) player);
            case "tictactoe" -> new TicTacToeController((TicTacToePlayer) player);
            case "go" -> new GoController((GoPlayer) player);
            default -> throw new IllegalArgumentException("Unknown game type: " + gameType);
        };
    }
}
