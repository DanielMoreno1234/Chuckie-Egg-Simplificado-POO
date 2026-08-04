/**
 * Responsável por acompanhar o progresso do jogador: pontuação,
 * ovos e milhos recolhidos, e tempo restante.
 * @author
 * Grupo P4g1
 * @version 2025-05-10
 * @inv eggsCollected >= 0, cornsCollected >= 0, timeRemaining >= 0
 */
class ProgressTracker {
    private int score;
    private int eggsCollected;
    private int cornsCollected;
    private double timeRemaining;
    private GameEngine gameEngine;

    /**
     * Inicializa o progresso do jogador para um novo nível com score a zero.
     * @param gameEngine instância do motor de jogo
     * @param initialTime tempo total do nível
     */
    public ProgressTracker(GameEngine gameEngine, double initialTime) {
        this.gameEngine = gameEngine;
        this.score = 0;
        this.eggsCollected = 0;
        this.cornsCollected = 0;
        this.timeRemaining = initialTime;
    }

    /**
     * Inicializa o progresso do jogador com um score inicial (mantém score entre níveis).
     * @param gameEngine instância do motor de jogo
     * @param initialTime tempo total do nível
     * @param scoreInicial pontuação a manter do nível anterior
     */
    public ProgressTracker(GameEngine gameEngine, double initialTime, int scoreInicial) {
        this.gameEngine = gameEngine;
        this.score = scoreInicial;
        this.eggsCollected = 0;
        this.cornsCollected = 0;
        this.timeRemaining = initialTime;
    }

    /**
     * Atualiza o tempo restante do nível.
     * @param deltaTime tempo decorrido desde a última atualização
     */
    public void update(double deltaTime) {
        timeRemaining -= deltaTime;
    }

    /**
     * Notifica o progresso com base num evento ocorrido no jogo.
     * @param event tipo de evento (ovo recolhido, milho, bónus)
     * @param value valor de pontuação a adicionar
     */
    public void notifyEvent(EventType event, int value) {
        switch (event) {
            case EGG_COLLECTED -> {
                score += value;
                eggsCollected++;
            }
            case CORN_COLLECTED -> {
                score += value;
                cornsCollected++;
            }
            case TIME_BONUS -> score += value;
            default -> {} // ignora eventos não tratados
        }
    }

    public int getScore() { return score; }
    public int getEggsCollected() { return eggsCollected; }
    public int getCornsCollected() { return cornsCollected; }
    public double getTimeRemaining() { return timeRemaining; }

    /**
     * Reinicia apenas o progresso de nível (mantém score acumulado).
     */
    public void resetLevelProgress() {
        eggsCollected = 0;
        cornsCollected = 0;
    }
}
