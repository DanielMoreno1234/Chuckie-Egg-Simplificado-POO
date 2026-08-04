import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CornTest {
    @Test
    void testCollectByPlayer() {
        GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
        Level level = new Level(1);
        Corn corn = new Corn(100, 100, engine, level, new DefaultRandomGenerator());

        Player player = new Player(100, 100, engine, level);
        corn.collect(player);

        assertTrue(corn.isCollected());
        assertEquals(50, engine.getScore());
    }

    @Test
    void testCollectByOpponent() {
        GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
        Level level = new Level(1);
        Corn corn = new Corn(100, 100, engine, level, new DefaultRandomGenerator());

        Opponent opponent = new Opponent(100, 100, OpponentType.GIANT_ROOSTER, 1,
                new GiantRoosterBehaviour(1000), engine, level);
        corn.collect(opponent);

        assertTrue(corn.isCollected());
        assertEquals(7, engine.getTotalCorns());
    }
}