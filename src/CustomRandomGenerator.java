/**
 * Interface para geração de números aleatórios.
 * @author Grupo P4g1
 * @version 10-05-2025
 */
interface CustomRandomGenerator {
    /**
     * Gera um número aleatório entre 0.0 (inclusive) e 1.0 (exclusive).
     * @return Um valor double pseudo-aleatório
     */
    double nextDouble();

    /**
     * Gera um número inteiro aleatório dentro de um intervalo.
     * @param min Valor mínimo (inclusive)
     * @param max Valor máximo (inclusive)
     * @return Um valor int pseudo-aleatório entre min e max
     */
    int getRandomInt(int min, int max);
}