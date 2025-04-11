package ca.ucalgary.seng.p3.client.gamelogic.tictactoe;

public interface GameType {
    Game execute(Board board);
    String title();
}
