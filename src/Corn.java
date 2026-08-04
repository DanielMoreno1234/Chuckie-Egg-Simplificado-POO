/**
 * Representa um item de milho colecionável.
 * Pode ser recolhido por jogadores ou consumido por oponentes com determinada probabilidade.
 * A probabilidade depende do tipo de oponente (COMMON_HEN, FAST_HEN, GIANT_ROOSTER).
 * Usa um gerador pseudo-aleatório injetado para facilitar testes e controlo de aleatoriedade.
 * @author Grupo P4g1
 * @version 10-05-2025
 * @inv random != null
 */
public class Corn extends GameObject implements Collectible {
    private boolean collected;
    private CustomRandomGenerator random;

    /**
     * Construtor da classe Corn.
     * @param x Posição X inicial
     * @param y Posição Y inicial
     * @param gameEngine Referência para o motor do jogo
     * @param level Referência para o nível atual
     * @param random Gerador de números aleatórios
     */
    public Corn(double x, double y, GameEngine gameEngine, Level level, CustomRandomGenerator random) {
        super(x, y, 8, 8, gameEngine, level);
        this.collected = false;
        this.random = random;
    }

    /**
     * Verifica se o milho foi recolhido.
     * @return true se foi recolhido, false caso contrário
     */
    public boolean isCollected() { return collected; }

    @Override
    public void collect(GameObject collector) {
        if (collected) return;

        if (collector instanceof Opponent opponent) {
            double probability = switch (opponent.getType()) {
                case COMMON_HEN -> 0.25;
                case FAST_HEN -> 0.50;
                case GIANT_ROOSTER -> 1.0;
                default -> 0.0;
            };

            if (random.nextDouble() >= probability) {
                return;
            }
        }

        collected = true;

        if (collector instanceof Player) {
            getGameEngine().notifyProgress(EventType.CORN_COLLECTED, 50);
        } else if (collector instanceof Opponent) {
            getGameEngine().decreaseAvailableCorns();
        }

        getGameEngine().removeGameObject(this);
    }

    @Override
    public void update(double deltaTime) {
        if (collected) return;

        for (GameObject obj : getGameEngine().getGameObjects()) {
            if (obj == this) continue;

            if ((obj instanceof Player || obj instanceof Opponent)
                    && this.getCollisionArea().intersects(obj.getCollisionArea())) {
                collect(obj);
                break;
            }
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Corn other)) return false;
        double dx = Math.abs(this.getPosition().getX() - other.getPosition().getX());
        double dy = Math.abs(this.getPosition().getY() - other.getPosition().getY());
        return dx < 0.01 && dy < 0.01;
    }

    @Override
    public int hashCode() {
        long xBits = Double.doubleToLongBits(Math.round(getPosition().getX() * 100));
        long yBits = Double.doubleToLongBits(Math.round(getPosition().getY() * 100));
        return Long.hashCode(xBits) * 31 + Long.hashCode(yBits);
    }
}