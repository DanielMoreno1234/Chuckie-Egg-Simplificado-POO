/**
 * Representa uma pena disparada por uma máquina de penas no jogo.
 * Move-se da direita para a esquerda e desaparece ao colidir com plataforma ou sair do ecrã.
 * @author Grupo P4g1
 * @version 10-05-2025
 */
class Feather extends GameObject {
    /**
     * Construtor da classe Feather.
     * @param x Posição X inicial
     * @param y Posição Y inicial
     * @param gameEngine Referência para o motor do jogo
     * @param level Referência para o nível atual
     */
    public Feather(double x, double y, GameEngine gameEngine, Level level) {
        super(x, y, 1, 1, gameEngine, level);
    }

    @Override
    public void update(double deltaTime) {
        Position pos = getPosition();
        double newX = pos.getX() - 400.0 * deltaTime;
        pos.setX(newX);
        updateCollisionArea();

        Level level = getLevel();
        if (newX > level.getScreenWidth() || level.hitsPlatform(newX, pos.getY())) {
            getGameEngine().removeGameObject(this);
        }
    }
}