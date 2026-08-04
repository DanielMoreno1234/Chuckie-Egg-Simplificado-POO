import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DefaultRandomGeneratorTest {
    @Test
    void testNextDouble() {
        DefaultRandomGenerator generator = new DefaultRandomGenerator();
        double value = generator.nextDouble();
        assertTrue(value >= 0.0 && value < 1.0);
    }

    @Test
    void testGetRandomInt() {
        DefaultRandomGenerator generator = new DefaultRandomGenerator();
        int value = generator.getRandomInt(1, 10);
        assertTrue(value >= 1 && value <= 10);
    }
}