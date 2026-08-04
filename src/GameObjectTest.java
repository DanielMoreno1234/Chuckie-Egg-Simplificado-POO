import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameObjectTest {
    private GameEngine engine = new GameEngine(OpponentType.COMMON_HEN);
    private Level level = new Level(1);

    @Test
    void testPositionAndCollision() {
        Player player = new Player(100, 100, engine, level);
        assertEquals(100, player.getPosition().getX());
        assertEquals(100, player.getPosition().getY());

        player.getPosition().setX(150);
        player.updateCollisionArea();
        assertEquals(150, player.getCollisionArea().getX());
    }
}