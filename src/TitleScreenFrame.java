import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class TitleScreenFrame extends JFrame {
    public TitleScreenFrame() {
        setTitle("Chuckie Egg Simplificado");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(800, 600);
        setLocationRelativeTo(null);

        TitlePanel panel = new TitlePanel();
        add(panel);

        // Inicia o jogo ao pressionar qualquer tecla
        panel.setFocusable(true);
        panel.requestFocusInWindow();
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                dispose();
                SwingUtilities.invokeLater(() -> new GameFrame(OpponentType.COMMON_HEN));
            }
        });
    }

    static class TitlePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            // Fundo preto
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, getWidth(), getHeight());

            // Fonte estilo retrô
            Font titleFont;
            try {
                titleFont = new Font("OCR-A", Font.BOLD, 48);
                if (!titleFont.getFamily().equals("OCR-A")) {
                    titleFont = new Font("Courier New", Font.BOLD, 48);
                }
            } catch (Exception e) {
                titleFont = new Font("Courier New", Font.BOLD, 48);
            }

            // Título centralizado
            g2d.setFont(titleFont);
            g2d.setColor(Color.YELLOW);
            String title = "Chuckie Egg Simplificado";
            FontMetrics fm = g2d.getFontMetrics();
            int titleWidth = fm.stringWidth(title);
            g2d.drawString(title, (getWidth() - titleWidth) / 2, getHeight() / 2 - 60);

            // Ualg no canto superior direito
            Font ualgFont;
            try {
                ualgFont = new Font("OCR-A", Font.BOLD, 32);
                if (!ualgFont.getFamily().equals("OCR-A")) {
                    ualgFont = new Font("Courier New", Font.BOLD, 32);
                }
            } catch (Exception e) {
                ualgFont = new Font("Courier New", Font.BOLD, 32);
            }
            g2d.setFont(ualgFont);
            g2d.setColor(Color.CYAN);
            String ualg = "UAlg";
            int ualgWidth = g2d.getFontMetrics().stringWidth(ualg);
            g2d.drawString(ualg, getWidth() - ualgWidth - 30, 50);

            // Créditos no canto superior esquerdo
            Font creditFont;
            try {
                creditFont = new Font("OCR-A", Font.PLAIN, 18);
                if (!creditFont.getFamily().equals("OCR-A")) {
                    creditFont = new Font("Courier New", Font.PLAIN, 18);
                }
            } catch (Exception e) {
                creditFont = new Font("Courier New", Font.PLAIN, 18);
            }
            g2d.setFont(creditFont);
            g2d.setColor(Color.WHITE);
            int y = 40;
            g2d.drawString("Feito por:", 30, y);
            g2d.drawString("Daniel Moreno - 79716", 30, y + 22);
            g2d.drawString("Rodrigo Silva - 79717", 30, y + 44);
            g2d.drawString("José Cabanas - 81426", 30, y + 66);

            // Mensagem para iniciar
            Font msgFont;
            try {
                msgFont = new Font("OCR-A", Font.BOLD, 28);
                if (!msgFont.getFamily().equals("OCR-A")) {
                    msgFont = new Font("Courier New", Font.BOLD, 28);
                }
            } catch (Exception e) {
                msgFont = new Font("Courier New", Font.BOLD, 28);
            }
            g2d.setFont(msgFont);
            g2d.setColor(Color.WHITE);
            String msg = "Pressiona qualquer tecla para iniciar";
            int msgWidth = g2d.getFontMetrics().stringWidth(msg);
            g2d.drawString(msg, (getWidth() - msgWidth) / 2, getHeight() / 2 + 80);
        }
    }
}
