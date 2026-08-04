import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GameController implements ActionListener, KeyListener {
    private GameEngine engine;
    private GameView view;
    private Timer timer;
    private static final int FPS = 30;
    private static final double DELTA_TIME = 1.0 / FPS;

    private JDialog introDialog;       // não usado neste trecho, mas mantido por compatibilidade
    private boolean isShowingIntro = false;
    private int lastLevelNumber;
    private boolean gameEndScreenShown = false; // Flag to prevent multiple screens

    public GameController(GameEngine engine, GameView view) {
        this.engine = engine;
        this.view = view;
        this.view.setFocusable(true);
        this.view.addKeyListener(this);

        this.lastLevelNumber = engine.getCurrentLevel().getLevelNumber();

        timer = new Timer(1000 / FPS, this);
        timer.start();

        // tenta exibir a intro; se ainda não houver Window, aguarda e tenta de novo
        showLevelIntro();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (engine.getState() == GameState.RUNNING) {
            int current = engine.getCurrentLevel().getLevelNumber();
            if (current != lastLevelNumber) {
                lastLevelNumber = current;
                timer.stop();
                showLevelIntro();
                return;
            }
            engine.update(DELTA_TIME);
            view.repaint();
        } else if (!gameEndScreenShown) {
            timer.stop();
            view.repaint();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        // fecha intro se estiver aberta
        if (isShowingIntro) {
            isShowingIntro = false;
            // o IntroScreen injeta o restart do timer sozinho
            return;
        }

        Direction dir = Direction.NONE;
        boolean jump = false;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_A -> dir = Direction.LEFT;
            case KeyEvent.VK_D -> dir = Direction.RIGHT;
            case KeyEvent.VK_W -> dir = Direction.UP;
            case KeyEvent.VK_S -> dir = Direction.DOWN;
            case KeyEvent.VK_SPACE -> jump = true;
            case KeyEvent.VK_Q -> System.exit(0);
            case KeyEvent.VK_R -> {
                if (engine.getState() != GameState.RUNNING) {
                    engine.restartGame();
                    view.repaint();
                    lastLevelNumber = engine.getCurrentLevel().getLevelNumber();
                    gameEndScreenShown = false; // Reset flag for new game
                    showLevelIntro();
                }
                return;
            }
        }

        if (dir != Direction.NONE) engine.setPlayerDirection(dir);
        if (jump) engine.playerJump();
        view.repaint();
    }

    @Override public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {
        if (switch (e.getKeyCode()) {
            case KeyEvent.VK_A, KeyEvent.VK_D, KeyEvent.VK_W, KeyEvent.VK_S -> true;
            default -> false;
        }) {
            engine.setPlayerDirection(Direction.NONE);
            view.repaint();
        }
    }

    private void showLevelIntro() {
        Window owner = SwingUtilities.getWindowAncestor(view);
        if (owner == null) {
            // janela ainda não está pronta: tenta novamente após o próximo ciclo de eventos
            SwingUtilities.invokeLater(this::showLevelIntro);
            return;
        }

        isShowingIntro = true;
        int lvl = engine.getCurrentLevel().getLevelNumber();
        int cycle = engine.getCycleCount(); // Obter o ciclo atual
        new IntroScreen(owner, lvl, () -> {
            isShowingIntro = false;
            timer.start();
        }, cycle).start(); // Passar o ciclo para a IntroScreen
    }
}