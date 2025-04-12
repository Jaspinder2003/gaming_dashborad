//package ca.ucalgary.seng.p3.client.games.tictactoe;
//
//import ca.ucalgary.seng.p3.client.games.GameInterface;
//import org.json.JSONObject;
//
//import java.io.PrintStream;
//import java.util.Scanner;
//
//public class TicTacToe implements GameInterface {
//    private static Input input;
//    private static Print print;
//
//    public static void main(String[] args) {
//        print = new Print(new PrintStream(System.out));
//        input = new Input(new Scanner(System.in), print);
//        GameRunner runner = new GameRunner(input, print);
//        runner.run();
//    }
//
//    @Override
//    public boolean updateGame(JSONObject move) {
//        return false;
//    }
//
//    @Override
//    public JSONObject getGameState() {
//        return null;
//    }
//
//    @Override
//    public String getWinner() {
//        return "";
//    }
//
//    @Override
//    public int getPlayerOneTurns() {
//        return 0;
//    }
//
//    @Override
//    public int getPlayerTwoTurns() {
//        return 0;
//    }
//
//    @Override
//    public JSONObject parseMove(String input) throws Exception {
//        return null;
//    }
//}
