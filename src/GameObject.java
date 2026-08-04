/**
 * Classe abstrata base para todos os objetos do jogo.
 * Contém posição, área de colisão, ligação ao motor de jogo e ao nível atual.
 * Deve ser estendida por jogadores, oponentes e objetos colecionáveis.
 * @author
 * Grupo P4g1
 * @version 2025-05-10
 * @inv position != null, collisionArea != null, gameEngine != null, level != null
 */
abstract class GameObject {
    private Position position;
    private Rectangle collisionArea;
    private GameEngine gameEngine;
    private Level level;

    /**
     * Constrói um GameObject com posição e dimensões iniciais.
     * @param x coordenada X inicial
     * @param y coordenada Y inicial
     * @param width largura da área de colisão
     * @param height altura da área de colisão
     * @param gameEngine referência ao motor de jogo
     * @param level nível atual
     */
    public GameObject(double x, double y, double width, double height, GameEngine gameEngine, Level level) {
        this.position = new Position(x, y);
        this.collisionArea = new Rectangle(x, y, width, height);
        this.gameEngine = gameEngine;
        this.level = level;
    }

    public Position getPosition() { return position; }
    public Rectangle getCollisionArea() { return collisionArea; }
    public GameEngine getGameEngine() { return gameEngine; }
    public Level getLevel() { return level; }

    public double getWidth() {
        return this.collisionArea.getWidth();
    }

    public double getHeight() {
        return this.collisionArea.getHeight();
    }

    /**
     * Atualiza a área de colisão com base na posição atual.
     */
    public void updateCollisionArea() {
        collisionArea.setX(position.getX());
        collisionArea.setY(position.getY());
    }

    /**
     * Método abstrato de atualização por frame. Deve ser implementado por subclasses.
     * @param deltaTime tempo decorrido desde o último frame
     */
    public abstract void update(double deltaTime);
}
