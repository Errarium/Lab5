import java.util.Scanner;

public class GameManager {
    private Player p1;
    private Player p2;
    private boolean playerOneTurn = false; // bc players switch turns first shot
    private Player activePlayer;
    private Player passivePlayer;

    private boolean setsAssigned = false;

    private boolean isObjectBall = true;
    private boolean hasPerseverance = false;

    public boolean gameOver = false;

    GameManager() {
        initPlayers();
    }

    private void initPlayers() {
        // Scanner input = new Scanner(System.in);
        // System.out.print("Player one name: ");
        // String playerOne = input.nextLine();
        // System.out.print("Player one name: ");
        // String playerTwo = input.nextLine();
        // input.close();

        // p1 = new Player(playerOne);
        // p2 = new Player(playerTwo);

        p1 = new Player("playerOne");
        p2 = new Player("playerTwo");

        currentPlayer();

        System.out.println(p1.getName() + ", " + p2.getName());
        System.out.println("" + passivePlayer.getName() + "'s turn.");
    }

    private void currentPlayer() {
        activePlayer = (playerOneTurn) ? p1 : p2;
        passivePlayer = (!playerOneTurn) ? p1 : p2;
    }

    private void switchTurns() {
        if (hasPerseverance == false) playerOneTurn = !playerOneTurn;
    }

    public boolean checkAssignedSets() {
        return setsAssigned;
    }
    public void assignPlayerSets(int identity) {
        if (identity < 1 || identity == 8 || identity > 15) {
            return;
        }
        activePlayer.assignSet(identity < 8);
        passivePlayer.assignSet(identity > 8);
        setsAssigned = true;

        System.out.println(activePlayer.getName() + " plays " + (identity < 8 ? "solids" : "stripes") + ", " + passivePlayer.getName() + " plays " + (identity > 8 ? "solids" : "stripes"));
    }

    public void scorePlayer(int index) {
        if (activePlayer.possess(index)) {
                activePlayer.Score();
                if(isObjectBall) hasPerseverance = true;
            }
        else if (passivePlayer.possess(index))
            passivePlayer.Score();

        if (isObjectBall) isObjectBall = false;

        System.out.println(
            "A: " + activePlayer.getName() + " score: " + activePlayer.getScore() + 
            ", P: " + passivePlayer.getName() + " score: " + passivePlayer.getScore());
    }

    public void endGame() {
        gameOver = true;
    }

    public void checkGameState() {
        
        if (gameOver){
            Lab5.pause(Lab5.ballTimer);
            System.out.println("" + ((activePlayer.getScore() == Table.ballQuota) ? activePlayer : passivePlayer).getName() + " wins!");
        } else {
            switchTurns();

            hasPerseverance = false;
            isObjectBall = true;
            currentPlayer();
            
            System.out.println("" + activePlayer.getName() + "'s turn.");
        }
    }
}
