/**
 * Implementação de CustomRandomGenerator usando a classe Random do Java.
 * @author Grupo P4g1
 * @version 10-05-2025
 * @inv A instância de Random não deve ser nula
 */
class DefaultRandomGenerator implements CustomRandomGenerator {
    private static final java.util.Random random = new java.util.Random();

    @Override
    public double nextDouble() {
        double value = random.nextDouble();
        return value;
    }

    @Override
    public int getRandomInt(int min, int max) {
        return random.nextInt(max - min + 1) + min;
    }
}