package ca.ucalgary.seng.p3.client.gamelogic.chess;

import java.util.Random;

public class PlayerPair {
    final Player whitePlayer;
    final Player blackPlayer;
    Player otherPlayer;

    public PlayerPair(ChessGame game) {
        this.whitePlayer = new Player(game, true);
        this.blackPlayer = new Player(game, false);
        whitePlayer.opponent = blackPlayer;
        blackPlayer.opponent = whitePlayer;
    }

    public Player getRandomPlayer() {
        Random random = new Random();
        if (random.nextBoolean()) {
            otherPlayer = blackPlayer;
            return whitePlayer;
        }
        else {
            otherPlayer = whitePlayer;
            return blackPlayer;
        }
    }

    public Player getOtherPlayer() {
        return otherPlayer;
    }
}
