import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// IntroScreen.java
/**
 * Tela de introdução para cada nível do jogo Chuckie Egg Simplificado.
 * Exibe o número do nível e do ciclo com animação de fade-in e fade-out.
 * @author Grupo P4g1
 * @version 25-05-2025
 */
public class IntroScreen extends JWindow {
    private final Window owner;
    private final int level;
    private final int cycle; // Novo: número do ciclo
    private float alpha = 0f;
    private final Timer fadeIn, hold, fadeOut;
    private final Runnable onComplete;

    public IntroScreen(Window owner, int level, Runnable onComplete, int cycle) {
        super(owner);
        this.owner = owner;
        this.level = level;
        this.cycle = cycle; // Armazena o ciclo
        this.onComplete = onComplete;
        setBackground(new Color(0, 0, 0, 0));
        initLayout();

        fadeIn  = new Timer(30, e -> animateIn());
        hold    = new Timer(1000, e -> startFadeOut());
        fadeOut = new Timer(30, e -> animateOut());
    }

    private void initLayout() {
        // Usa java.awt.Rectangle explicitamente para evitar ambiguidade
        java.awt.Rectangle bounds = owner.getBounds();
        setBounds(bounds);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Color.YELLOW);
                g2.setFont(new Font("Impact", Font.BOLD, 72));

                // Desenhar "LEVEL X"
                String levelText = "LEVEL " + level;
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(levelText);
                int textHeight = fm.getAscent();
                g2.drawString(
                        levelText,
                        (getWidth() - textWidth) / 2,
                        (getHeight() + textHeight) / 2 - 30 // Ajuste para cima
                );

                // Desenhar "CYCLE X"
                g2.setFont(new Font("Impact", Font.BOLD, 48)); // Fonte menor para o ciclo
                String cycleText = "CYCLE " + cycle;
                fm = g2.getFontMetrics();
                textWidth = fm.stringWidth(cycleText);
                textHeight = fm.getAscent();
                g2.drawString(
                        cycleText,
                        (getWidth() - textWidth) / 2,
                        (getHeight() + textHeight) / 2 + 30 // Ajuste para baixo
                );
            }
        };
        panel.setOpaque(false);
        setContentPane(panel);
    }

    private void animateIn() {
        alpha = Math.min(1f, alpha + 0.05f);
        repaint();
        if (alpha >= 1f) {
            fadeIn.stop();
            hold.start();
        }
    }

    private void startFadeOut() {
        hold.stop();
        fadeOut.start();
    }

    private void animateOut() {
        alpha = Math.max(0f, alpha - 0.05f);
        repaint();
        if (alpha <= 0f) {
            fadeOut.stop();
            setVisible(false);
            onComplete.run();
        }
    }

    public void start() {
        setVisible(true);
        fadeIn.start();
    }
}