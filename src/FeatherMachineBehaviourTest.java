import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeatherMachineBehaviourTest {
    @Test
    void testFeatherShooting() {
        GameEngine engine = new GameEngine(OpponentType.FEATHER_MACHINE);
        Level level = new Level(1);
        Opponent opponent = new Opponent(600, 100, OpponentType.FEATHER_MACHINE, 0,
                new FeatherMachineBehaviour(), engine, level);

        int initialObjects = engine.getGameObjects().size();
        opponent.update(3.1);
        int newObjects = engine.getGameObjects().size();

        assertEquals(initialObjects + 1, newObjects);
    }
}