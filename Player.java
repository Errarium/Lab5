import java.util.HashSet;
import java.util.Set;

public class Player {
    private String name;
    private int score = 0;

    private Set<Integer> ballSet = new HashSet<>();

    Player(String chosenName) {
        name = chosenName;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public void assignSet(boolean statement) {
        ballSet = (statement)
                ? new HashSet<>(Set.of(1, 2, 3, 4, 5, 6, 7))
                : new HashSet<>(Set.of(9, 10, 11, 12, 13, 14, 15));
    }

    public boolean possess(int i) {
        return ballSet.contains(i);
    }

    public void Score() {
        score++;
    }
}
