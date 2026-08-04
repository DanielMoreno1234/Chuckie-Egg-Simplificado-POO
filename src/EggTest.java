import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EggTest {
    @Test
    void testCollectByPlayer() {
        GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
        Level level = new Level(1);
        Egg egg = new Egg(100, 100, engine, level);

        Player player = new Player(100, 100, engine, level);
        egg.collect(player);

        assertTrue(egg.isCollected());
        assertEquals(100, engine.getScore());
    }

    @Test
    void testCollectByOpponent() {
        GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
        Level level = new Level(1);
        Egg egg = new Egg(100, 100, engine, level);

        Opponent opponent = new Opponent(100, 100, OpponentType.COMMON_HEN, 1,
                new HorizontalPatrolBehaviour(new DefaultRandomGenerator()), engine, level);
        egg.collect(opponent);

        assertFalse(egg.isCollected());
    }
}