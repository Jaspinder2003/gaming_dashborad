package commonfiles.commands.chess.GameLogic_to_GUI;

public class GameOverInfo {
    public boolean checkmate;       // if checkmate then true, if draw then false
    // if checkmate, winner is determined by value of whiteMoved in Move command

    public GameOverInfo(boolean checkmate) {
        this.checkmate = checkmate;
    }
}
