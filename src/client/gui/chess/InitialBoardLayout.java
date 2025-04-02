package client.gui.chess;

import java.util.Map;
import static java.util.Map.entry;

public class InitialBoardLayout {
    public static Map<String, Character> whitePieceLayout;        // Element example: key = "d1" and value = 'Q'
    public static Map<String, Character> blackPieceLayout;        // Element example: key = "f7" and value = 'P'

    static {
        whitePieceLayout = Map.ofEntries(
                entry("a1", 'R'),
                entry("b1", 'N'),
                entry("c1", 'B'),
                entry("d1", 'Q'),
                entry("e1", 'K'),
                entry("f1", 'B'),
                entry("g1", 'N'),
                entry("h1", 'R'),
                entry("a2", 'P'),
                entry("b2", 'P'),
                entry("c2", 'P'),
                entry("d2", 'P'),
                entry("e2", 'P'),
                entry("f2", 'P'),
                entry("g2", 'P'),
                entry("h2", 'P')
        );

        blackPieceLayout = Map.ofEntries(
                entry("a8", 'R'),
                entry("b8", 'N'),
                entry("c8", 'B'),
                entry("d8", 'Q'),
                entry("e8", 'K'),
                entry("f8", 'B'),
                entry("g8", 'N'),
                entry("h8", 'R'),
                entry("a7", 'P'),
                entry("b7", 'P'),
                entry("c7", 'P'),
                entry("d7", 'P'),
                entry("e7", 'P'),
                entry("f7", 'P'),
                entry("g7", 'P'),
                entry("h7", 'P')
        );
    }
}
