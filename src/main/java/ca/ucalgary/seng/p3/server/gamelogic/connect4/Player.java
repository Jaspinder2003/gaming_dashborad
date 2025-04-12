package ca.ucalgary.seng.p3.server.gamelogic.connect4;

/* Player class is used to represent individual players playing the game.
 * Keeps track of player stats such as name, selected symbol, number of discs placed and
 * number of wins. */

public class Player {
    private String name;
    private String selectedSymbol;
    private int numberOfDiscPlaced;
    private int numberOfWins;

    public Player(String name, String selectedSymbol){
        this.name = name;
        this.selectedSymbol = selectedSymbol;
        this.numberOfDiscPlaced = 0;
        this.numberOfWins = 0;
    }

    public void addWin(){
        this.numberOfWins++;
    }

    public String getSelectedSymbol(){
        return this.selectedSymbol;
    }

    public int getNumberOfWins(){
        return this.numberOfWins;
    }

    public int getNumberOfDiscPlaced(){
        return this.numberOfDiscPlaced;
    }

    public String getName(){
        return this.name;
    }

    // ✅ New update methods for UI/logging feedback
    // AI coded part(Did by a group member who knows nothing about connect4)

    public void updateMove(int column, int row) {
        System.out.println(name + " placed a disc at column " + column + ", row " + row);
        this.numberOfDiscPlaced++;
    }

    public void updatePassTurn() {
        System.out.println(name + " has passed their turn.");
    }

    public void updateSurrender() {
        System.out.println(name + " has surrendered.");
    }

    public void updateFinishGame(boolean won) {
        if (won) {
            System.out.println("🎉 " + name + " wins the game!");
            this.addWin();
        } else {
            System.out.println("❌ " + name + " lost the game.");
        }
    }
}

