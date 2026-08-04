/**
 * Comportamento de patrulha horizontal para oponentes no jogo.
 * Controla o movimento horizontal entre as bordas das plataformas.
 * @author Grupo P4g1
 * @version 10-05-2025
 * @inv random != null
 */
class HorizontalPatrolBehaviour implements IBehaviour {
    private double direction = 1;
    private final CustomRandomGenerator random;

    /**
     * Construtor da classe HorizontalPatrolBehaviour.
     * @param random Gerador de números aleatórios
     */
    public HorizontalPatrolBehaviour(CustomRandomGenerator random) {
        this.random = random;
    }

    @Override
    public void updateOpponent(Opponent opponent, double deltaTime) {
        Level level = opponent.getLevel();
        Position pos = opponent.getPosition();
        double speed = 10.0;
        double oldX = pos.getX();
        double newX = oldX + direction * speed;

        double platformY = getCurrentPlatformY(level, pos.getY());
        double left = level.getPlatformLeftEdge(platformY);
        double right = level.getPlatformRightEdge(platformY);

        if (newX < left || newX > right) {
            direction *= -1;
            newX = oldX + direction * speed;
        }

        pos.setX(newX);
        opponent.updateCollisionArea();
    }

    /**
     * Obtém a coordenada Y da plataforma atual.
     * @param level Nível atual
     * @param y Posição Y atual
     * @return Coordenada Y da plataforma
     */
    private double getCurrentPlatformY(Level level, double y) {
        for (double platformY : level.getPlatformEdges().keySet()) {
            if (Math.abs(y - platformY) < 1.0) {
                return platformY;
            }
        }
        return y;
    }
}