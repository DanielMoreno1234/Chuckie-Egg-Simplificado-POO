/**
 * Representa uma posição em espaço 2D com coordenadas X e Y.
 * @author Grupo P4g1
 * @version 10-05-2025
 * @inv x e y devem ser valores finitos
 */
class Position {
    private double x;
    private double y;

    /**
     * Construtor da classe Position.
     * @param x Coordenada X
     * @param y Coordenada Y
     * @throws IllegalArgumentException Se as coordenadas não forem finitas
     */
    public Position(double x, double y) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Position coordinates must be finite");
        }
        this.x = x;
        this.y = y;
    }

    /**
     * Obtém a coordenada X.
     * @return Valor da coordenada X
     */
    public double getX() { return x; }

    /**
     * Obtém a coordenada Y.
     * @return Valor da coordenada Y
     */
    public double getY() { return y; }

    /**
     * Define a coordenada X.
     * @param x Novo valor da coordenada X
     */
    public void setX(double x) { this.x = x; }

    /**
     * Define a coordenada Y.
     * @param y Novo valor da coordenada Y
     */
    public void setY(double y) { this.y = y; }

    /**
     * Verifica se esta posição está próxima de outra posição.
     * @param other Outra posição a comparar
     * @param tolerance Tolerância de distância
     * @return true se estiver dentro da tolerância, false caso contrário
     */
    public boolean isNear(Position other, double tolerance) {
        return Math.abs(this.getX() - other.getX()) <= tolerance &&
                Math.abs(this.getY() - other.getY()) <= tolerance;
    }
}