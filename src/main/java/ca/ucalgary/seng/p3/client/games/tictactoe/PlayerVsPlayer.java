package ca.ucalgary.seng.p3.client.games.tictactoe;


public class PlayerVsPlayer {

    public Player[] createPlayers(Input input, String localMarker) {
        Player[] players = new Player[2];
        if (localMarker.equals("x")) {
            players[0] = new HumanPlayer(input, "x"); // Player 1
            players[1] = new HumanPlayer(input, "o"); // Player 2
        } else {
            players[0] = new HumanPlayer(input, "o"); // Player 1
            players[1] = new HumanPlayer(input, "x"); // Player 2
        }
        return players;
    }
}

