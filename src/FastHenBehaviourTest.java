import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FastHenBehaviourTest {
    @Test
    void testMovement() {
        GameEngine engine = new GameEngine(OpponentType.FAST_HEN);
        Level level = new Level(1);
        Opponent opponent = new Opponent(200, 100, OpponentType.FAST_HEN, 1.5,
                new FastHenBehaviour(new DefaultRandomGenerator()), engine, level);

        double initialX = opponent.getPosition().getX();
        opponent.update(0.1);
        double newX = opponent.getPosition().getX();

        assertNotEquals(initialX, newX);
    }
}