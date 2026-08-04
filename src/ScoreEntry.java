import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Gerencia o placar de pontuações do jogo.
 * @author Grupo P4g1
 * @version 10-05-2025
 * @inv scores não pode ser null
 */
class Scoreboard {
    private List<ScoreEntry> scores;

    /**
     * Construtor da classe Scoreboard.
     */
    public Scoreboard() {
        this.scores = new ArrayList<>();
    }

    /**
     * Adiciona uma nova pontuação ao placar.
     * @param score Pontuação a ser adicionada
     * @param levels Níveis completados
     */
    public void addScore(int score, int levels) {
        scores.add(new ScoreEntry(score, levels));
        scores.sort(Comparator.comparingInt(ScoreEntry::getScore).reversed());
    }

    /**
     * Mantém apenas as últimas n pontuações na lista.
     * @param n número máximo de pontuações a manter
     */
    public void trimToLast(int n) {
        if (scores.size() > n) {
            // Remove as mais antigas (após ordenar por score, as últimas são as mais baixas)
            scores = new ArrayList<>(scores.subList(0, n));
        }
    }

    /**
     * Obtém a lista de pontuações ordenadas.
     * @return Lista imutável de pontuações
     */
    public List<ScoreEntry> getScores() {
        return Collections.unmodifiableList(scores);
    }
}