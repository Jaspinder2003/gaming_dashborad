package commonfiles.commands;

public class StartGame extends FindingOpponentCommand {
    // Sent from server to client once an opponent has been found and the game has been
    // created and a Player object has been assigned to ClientHandler

    public StartGame() {
        super("START");
    }
}
