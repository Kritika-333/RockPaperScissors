import java.util.List;
import java.util.Map;
import java.util.Random;

public class CheatStrategy implements Strategy {
    private final Random rnd = new Random();

    @Override
    public Move nextMove(Move lastPlayer, Map<Move, Integer> playerCounts, List<Move> playerHistory) {
        if (lastPlayer == null) {
            return Move.values()[rnd.nextInt(3)];
        }
        // pick the move that beats the player's last move (cheating)
        return lastPlayer.beatenBy();
    }

    @Override
    public String name() { return "Cheat"; }
}
