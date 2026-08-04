import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    @Test
    void testLevelInitialization() {
        GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
        assertNotNull(engine.getCurrentLevel());
        assertTrue(engine.getGameObjects().size() > 0);
    }

    @Test
    void testPlayerMovement() {
        GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
        Player player = engine.getPlayer();
        double initialX = player.getPosition().getX();

        engine.setPlayerDirection(Direction.RIGHT);
        engine.update(0.1);

        assertNotEquals(initialX, player.getPosition().getX());
    }
}