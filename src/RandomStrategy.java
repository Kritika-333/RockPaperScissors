import java.util.List;
import java.util.Map;
import java.util.Random;

public class RandomStrategy implements Strategy {
    private final Random rnd = new Random();

    @Override
    public Move nextMove(Move lastPlayer, Map<Move, Integer> playerCounts, List<Move> playerHistory) {
        return Move.values()[rnd.nextInt(3)];
    }

    @Override
    public String name() { return "Random"; }
}
