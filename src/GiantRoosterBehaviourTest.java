import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GiantRoosterBehaviourTest {
    @Test
    void testCornCollection() {
        GameEngine engine = new GameEngine(OpponentType.GIANT_ROOSTER);
        Level level = new Level(1);
        Opponent opponent = new Opponent(0, 700, OpponentType.GIANT_ROOSTER, 100,
                new GiantRoosterBehaviour(1000), engine, level);
        Corn corn = new Corn(50, 700, engine, level, new DefaultRandomGenerator());
        engine.addGameObject(corn);

        opponent.update(1.1);
        assertTrue(corn.isCollected());
    }
}