package commonfiles.commands.chess.GameLogic_to_GUI;

import commonfiles.commands.chess.ChessCommand;

public class GetPromotionType extends ChessCommand {
    // Prompt user to select the type of piece they want to promote their pawn to
    // and send back a PromotionSelection then wait for a Move command
    // Options are Queen, Rook, Knight, or Bishop

    public GetPromotionType() {
        super("GET_PROMOTION_TYPE");
    }
}
