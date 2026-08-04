import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FlightBehaviourTest {
    private GameEngine engine = new GameEngine(OpponentType.GIANT_ROOSTER);
    private Level level = new Level(1);

    @Test
    void testMovementAfterRelease() {
        FlightBehaviour behaviour = new FlightBehaviour(0.1);
        Opponent opponent = new Opponent(0, 700, OpponentType.GIANT_ROOSTER, 100,
                behaviour, engine, level);

        opponent.update(0.2);
        double initialX = opponent.getPosition().getX();

        opponent.update(0.1);
        double newX = opponent.getPosition().getX();

        assertNotEquals(initialX, newX, 0.001);
    }

    @Test
    void testInitialCagedState() {
        FlightBehaviour behaviour = new FlightBehaviour(1000);
        Opponent opponent = new Opponent(0, 700, OpponentType.GIANT_ROOSTER, 100,
                behaviour, engine, level);

        double initialX = opponent.getPosition().getX();
        opponent.update(0.1);
        assertEquals(initialX, opponent.getPosition().getX(), 0.001);
    }
}