/**
 * Comportamento específico para máquinas de penas no jogo.
 * Controla o disparo periódico de penas em intervalos regulares.
 * @author Grupo P4g1
 * @version 10-05-2025
 */
class FeatherMachineBehaviour implements IBehaviour {
    private double lastShotTime = 0;

    @Override
    public void updateOpponent(Opponent opponent, double deltaTime) {
        lastShotTime += deltaTime;
        if (lastShotTime >= 1.0) {
            shootFeather(opponent);
            lastShotTime = 0;
        }
    }

    /**
     * Dispara uma pena a partir da posição do oponente.
     * @param opponent Oponente que dispara a pena
     */
    private void shootFeather(Opponent opponent) {
        GameEngine engine = opponent.getGameEngine();
        Feather feather = new Feather(
                opponent.getPosition().getX(),
                opponent.getPosition().getY() - 10,
                engine,
                opponent.getLevel()
        );
        engine.addGameObject(feather);
    }
}