import java.util.Scanner;

public class GameManager {
    private Player p1;
    private Player p2;
    private boolean playerOneTurn = true;
    private Player activePlayer;
    private Player passivePlayer;

    private boolean setsAssigned = false;

    public boolean gameInProgress = true;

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
    }

    private void currentPlayer() {
        activePlayer = (playerOneTurn) ? p1 : p2;
        passivePlayer = (!playerOneTurn) ? p1 : p2;
    }

    public void switchTurns() {
        playerOneTurn = !playerOneTurn;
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

    public void checkGameState() {
        currentPlayer();

        // check for wins and loss

        // handle turns
    }

    public void scorePlayer(int i) {
        if (activePlayer.possess(i))
            activePlayer.Score();
        else if (passivePlayer.possess(i))
            passivePlayer.Score();
    }

    public void endGame() {
        gameInProgress = false;
    }
}
