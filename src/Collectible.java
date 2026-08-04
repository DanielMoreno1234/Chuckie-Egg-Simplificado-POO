/**
 * Interface que define um objeto colecionável no jogo.
 */
public interface Collectible {
    /**
     * Metodo para recolher o objeto colecionável.
     * @param collector O objeto que está a recolher este item
     */
    void collect(GameObject collector);
}