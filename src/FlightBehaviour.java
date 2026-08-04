/**
 * Comportamento específico para voo de galos gigantes no jogo.
 * Controla o movimento horizontal e o tempo de libertação da gaiola inicial.
 * @author Grupo P4g1
 * @version 10-05-2025
 * @inv direction deve ser 1 ou -1
 */
class FlightBehaviour implements IBehaviour {
    private double direction = 1;
    private boolean isCaged = true;
    private double cageTimer;
    private double releaseTime;

    /**
     * Construtor da classe FlightBehaviour.
     * @param releaseTime Tempo até a libertação da gaiola
     */
    public FlightBehaviour(double releaseTime) {
        this.releaseTime = releaseTime;
        this.cageTimer = 0;
    }

    @Override
    public void updateOpponent(Opponent opponent, double deltaTime) {
        if (isCaged) {
            cageTimer += deltaTime;
            if (cageTimer >= releaseTime) {
                isCaged = false;
            }
            return;
        }

        Level level = opponent.getLevel();
        double speed = opponent.getSpeed();
        Position pos = opponent.getPosition();
        double newX = pos.getX() + direction * speed * deltaTime;

        if (newX > level.getScreenWidth()) {
            newX = 0;
            Player player = opponent.getGameEngine().getPlayer();
            pos.setY(player.getPosition().getY());
        }

        pos.setX(newX);
    }
}