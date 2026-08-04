/**
 * Comportamento específico para o Galo Gigante no jogo.
 * Controla o tempo de libertação e o movimento horizontal após ser libertado.
 * Inclui a gestão de uma gaiola que prende o galo no início.
 * @author Grupo P4g1
 * @version 25-05-2025
 * @inv releaseTime deve ser um valor positivo
 */
class GiantRoosterBehaviour implements IBehaviour {
    private double releaseTime;
    private boolean isReleased = false;
    private boolean isCageVisible = true; // Novo: controla a visibilidade da gaiola

    /**
     * Construtor da classe GiantRoosterBehaviour.
     * @param releaseTime Tempo até a libertação do galo
     */
    public GiantRoosterBehaviour(double releaseTime) {
        this.releaseTime = releaseTime;
    }

    @Override
    public void updateOpponent(Opponent opponent, double deltaTime) {
        GameEngine engine = opponent.getGameEngine();
        double timeRemaining = engine.getTimeRemaining();

        if (!isReleased && timeRemaining <= releaseTime) {
            isReleased = true;
            isCageVisible = false; // Desativa a gaiola quando o galo é liberado
        }

        if (isReleased) {
            Position pos = opponent.getPosition();
            Level level = opponent.getLevel();
            double oldX = pos.getX();
            double newX = oldX + opponent.getSpeed() * deltaTime;

            if (newX > level.getScreenWidth()) {
                newX = -0.0;
                pos.setY(engine.getPlayer().getPosition().getY());
            }

            pos.setX(newX);
            opponent.updateCollisionArea();
        }
    }

    /**
     * Verifica se a gaiola ainda deve ser exibida.
     * @return true se a gaiola deve ser visível, false caso contrário
     */
    public boolean isCageVisible() {
        return isCageVisible;
    }
}