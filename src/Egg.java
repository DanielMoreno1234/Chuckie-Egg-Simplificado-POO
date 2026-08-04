/**
 * Representa um ovo colecionável no jogo.
 * Só pode ser recolhido pelo jogador.
 * @author Grupo P4g1
 * @version 10-05-2025
 */
public class Egg extends GameObject implements Collectible {
    private boolean collected;

    /**
     * Construtor da classe Egg.
     * @param x Posição X inicial
     * @param y Posição Y inicial
     * @param engine Referência para o motor do jogo
     * @param level Referência para o nível atual
     */
    public Egg(double x, double y, GameEngine engine, Level level) {
        super(x, y, 8, 8, engine, level);
        this.collected = false;
    }

    /**
     * Verifica se o ovo foi recolhido.
     * @return true se foi recolhido, false caso contrário
     */
    public boolean isCollected() {
        return collected;
    }

    @Override
    public void collect(GameObject collector) {
        if (collected) return;
        if (!(collector instanceof Player)) return;

        collected = true;
        getGameEngine().notifyProgress(EventType.EGG_COLLECTED, 100);
        getGameEngine().removeGameObject(this);
    }

    @Override
    public void update(double deltaTime) {
    }
}