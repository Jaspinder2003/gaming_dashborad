package server.gamelogic.chess;

public class ReflectiveInstantiationException extends RuntimeException {
    public ReflectiveInstantiationException() {
        super("Reflective instantiation attempted in promotePawn() failed");
    }
}
