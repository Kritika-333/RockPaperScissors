import java.util.List;
import java.util.Map;

public interface Strategy {
    Move nextMove(Move lastPlayer, Map<Move, Integer> playerCounts, List<Move> playerHistory);
    String name();
}
