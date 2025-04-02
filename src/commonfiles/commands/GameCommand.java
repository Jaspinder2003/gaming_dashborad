package commonfiles.commands;

public abstract class GameCommand extends Command {
    public final String gameName;

    public GameCommand(String type, String gameName) {
        super("GAME", type);
        this.gameName = gameName;
    }
}
