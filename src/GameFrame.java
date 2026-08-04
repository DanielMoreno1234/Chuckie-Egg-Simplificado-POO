import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * Janela principal do jogo Chuckie Egg Simplificado, configurando o MVC.
 */
public class GameFrame extends JFrame {
    public GameFrame(OpponentType opponentType) {
        setTitle("Chuckie Egg Simplified");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true); // agora permite redimensionar

        GameEngine engine = new GameEngine(opponentType);
        GameView view = new GameView(engine);
        GameController controller = new GameController(engine, view);

        add(view);
        pack();
        setMinimumSize(new Dimension(600, 600)); // define um mínimo razoável
        setLocationRelativeTo(null);
        setVisible(true);

        // atualiza a escala sempre que a janela é redimensionada
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                view.revalidate();
                view.repaint();
            }
        });
    }
}
