/**
 * Representa uma entrada no placar de pontuações.
 * @author Grupo P4g1
 * @version 10-05-2025
 */
class ScoreEntry {
    private int score;
    private int levels;

    /**
     * Construtor da classe ScoreEntry.
     * @param score Pontuação alcançada
     * @param levels Níveis completados
     */
    public ScoreEntry(int score, int levels) {
        this.score = score;
        this.levels = levels;
    }

    /**
     * Obtém a pontuação.
     * @return Valor da pontuação
     */
    public int getScore() { return score; }

    /**
     * Obtém o número de níveis completados.
     * @return Número de níveis
     */
    public int getLevels() { return levels; }
}