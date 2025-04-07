package main.java.server.gamelogic.chess;

import java.util.List;

public interface IPiece {
    List<Square> findMoveOptions();
}
