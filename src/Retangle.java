/**
 * Representa uma área de colisão retangular no plano 2D.
 * Usada para detetar interseções entre objetos do jogo.
 * A origem do retângulo é o canto superior esquerdo (x, y).
 * Pode ser atualizada dinamicamente sem ser recriada.
 * @author
 * Grupo P4g1
 * @version 2025-05-10
 * @inv width >= 0 && height >= 0
 */
class Rectangle {
    private double x, y, width, height;

    /**
     * Construtor de retângulo.
     * @param x posição X do canto superior esquerdo
     * @param y posição Y do canto superior esquerdo
     * @param width largura (≥ 0)
     * @param height altura (≥ 0)
     */
    public Rectangle(double x, double y, double width, double height) {
        if (width < 0 || height < 0)
            throw new IllegalArgumentException("Width and height must be non-negative");
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }

    /**
     * Verifica se este retângulo colide com outro.
     * A colisão é detetada se houver sobreposição em ambas as dimensões.
     * @param other outro retângulo
     * @return true se colidir
     */
    public boolean intersects(Rectangle other) {
        return this.x < other.x + other.width &&
                this.x + this.width > other.x &&
                this.y < other.y + other.height &&
                this.y + this.height > other.y;
    }

    /**
     * Compara igualdade com base em posição e dimensões.
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Rectangle other)) return false;
        return Math.abs(this.x - other.x) < 0.01 &&
                Math.abs(this.y - other.y) < 0.01 &&
                Math.abs(this.width - other.width) < 0.01 &&
                Math.abs(this.height - other.height) < 0.01;
    }

    @Override
    public int hashCode() {
        int hash = 17;
        hash = 31 * hash + Double.hashCode(Math.round(x * 100));
        hash = 31 * hash + Double.hashCode(Math.round(y * 100));
        hash = 31 * hash + Double.hashCode(Math.round(width * 100));
        hash = 31 * hash + Double.hashCode(Math.round(height * 100));
        return hash;
    }
}
