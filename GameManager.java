import java.util.Scanner;

public class GameManager {
    public boolean gameInProgress = true;

    private Player p1;
    private Player p2;
    private boolean playerOneTurn = true;
    private Player activePlayer;
    private Player passivePlayer;

    GameManager() {
        // initPlayers();
    }
    private void initPlayers() {
        Scanner input = new Scanner(System.in);
        System.out.print("Player one name: ");
        String playerOne = input.nextLine();
        System.out.print("Player one name: ");
        String playerTwo = input.nextLine();
        input.close();

        p1 = new Player(playerOne);
        p2 = new Player(playerTwo);

        currentPlayer();

        System.out.println(p1.getName() + ", " + p2.getName());
    }

    private void currentPlayer() {
        activePlayer = (playerOneTurn) ? p1: p2;
        passivePlayer = (!playerOneTurn) ? p1: p2;
    }
    public void switchTurns() {
        playerOneTurn = !playerOneTurn;
    }

    public void assignPlayerSets(int identity) {
        activePlayer.assignSet(2 <= identity && identity <= 8);
        passivePlayer.assignSet(!(9 <= identity && identity <= 15));
        if (activePlayer.possess(identity) == passivePlayer.possess(identity)) System.err.println("Error occurred while assigning sets.");
    }

    public void scorePlayer(int i) {
        if (activePlayer.possess(i)) activePlayer.Score();
        else if (passivePlayer.possess(i)) passivePlayer.Score();
    }

    public void checkGameState() {
        currentPlayer();

        // check for wins and loss

        // handle turns
    }

    public void endGame() {
        gameInProgress = false;
    }
}
