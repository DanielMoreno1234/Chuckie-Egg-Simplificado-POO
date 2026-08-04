import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    private GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
    private Level level = new Level(1);

    @Test
    void testInitialState() {
        Player player = new Player(100, 100, engine, level);
        assertEquals(3, player.getLives());
    }

    @Test
    void testJump() {
        Player player = new Player(100, 100, engine, level);
        double initialY = player.getPosition().getY();

        player.jump();
        player.update(0.1);
        assertTrue(player.getPosition().getY() > initialY);
    }

    @Test
    void testLifeManagement() {
        Player player = new Player(100, 100, engine, level);
        player.decrementLives(1);
        assertEquals(2, player.getLives());
    }
}