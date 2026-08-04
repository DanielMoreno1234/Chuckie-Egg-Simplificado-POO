import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HorizontalPatrolBehaviourTest {
    private GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
    private Level level = new Level(1);
    private DefaultRandomGenerator random = new DefaultRandomGenerator();

    @Test
    void testPatrolMovement() {
        HorizontalPatrolBehaviour behaviour = new HorizontalPatrolBehaviour(random);
        Opponent opponent = new Opponent(200, 100, OpponentType.COMMON_HEN, 1,
                behaviour, engine, level);
        double initialX = opponent.getPosition().getX();
        opponent.update(0.1);
        assertNotEquals(initialX, opponent.getPosition().getX());
    }

    @Test
    void testDirectionChange() {
        HorizontalPatrolBehaviour behaviour = new HorizontalPatrolBehaviour(random);
        Opponent opponent = new Opponent(10, 100, OpponentType.COMMON_HEN, 1,
                behaviour, engine, level);
        opponent.update(0.1);
        opponent.update(0.1);
        assertTrue(opponent.getPosition().getX() > 10);
    }
}