package ca.ucalgary.seng.p3.client.games.tictactoe;

public interface GameType {
    Game execute(Board board);
    String title();
}
