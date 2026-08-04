/**
 * Interface que define o comportamento dos oponentes no jogo, usando o padrão Strategy.
 * @author Grupo P4g1
 * @version 10-05-2025
 */
interface IBehaviour {
    /**
     * Atualiza o estado do oponente com base no tempo decorrido.
     * @param opponent Oponente a ser atualizado
     * @param deltaTime Tempo decorrido desde a última atualização
     */
    void updateOpponent(Opponent opponent, double deltaTime);
}