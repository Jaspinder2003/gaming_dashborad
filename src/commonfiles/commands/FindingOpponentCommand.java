package commonfiles.commands;

public abstract class FindingOpponentCommand extends Command {

    public FindingOpponentCommand(String type) {
        super("FINDING_OPPONENT", type);
    }
}
