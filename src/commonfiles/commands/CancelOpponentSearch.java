package commonfiles.commands;

public class CancelOpponentSearch extends FindingOpponentCommand {
    // Sent from client to server if user decided to cancel the process of being matched with an opponent

    public CancelOpponentSearch() {
        super("CANCEL");
    }
}
