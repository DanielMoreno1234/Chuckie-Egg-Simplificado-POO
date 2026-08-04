import java.awt.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GameView extends JPanel {
    private static final int BASE_WIDTH = 1000;
    private static final int BASE_HEIGHT = 1000;

    private static final int EGG_DRAW_WIDTH = 20;
    private static final int EGG_DRAW_HEIGHT = 30;
    private static final int PLAYER_DRAW_WIDTH = 23;
    private static final int PLAYER_DRAW_HEIGHT = 50;

    private double scaleX = 1.0, scaleY = 1.0;

    private GameEngine engine;
    private BufferedImage backgroundImage, eggImage, platformImage;
    private BufferedImage henRightImage, henLeftImage, fastHenRightImage, fastHenLeftImage;
    private BufferedImage giantRoosterImage, featherMachineImage;
    private BufferedImage cornImage, featherImage;
    private BufferedImage playerImageLeft, playerImageRight;
    private BufferedImage cageImage; // Novo: imagem da gaiola

    public GameView(GameEngine engine) {
        this.engine = engine;
        setPreferredSize(new Dimension(BASE_WIDTH, BASE_HEIGHT));

        try { backgroundImage = ImageIO.read(new File("imagens/fundo.png")); } catch (Exception e) {}
        try { eggImage = ImageIO.read(new File("imagens/Ovo.png")); } catch (Exception e) {}
        try { playerImageRight = ImageIO.read(new File("imagens/player.png")); } catch (Exception e) {}
        try { playerImageLeft = ImageIO.read(new File("imagens/player2.png")); } catch (Exception e) {}
        try { platformImage = ImageIO.read(new File("imagens/plataforma.png")); } catch (Exception e) {}
        try { henRightImage = ImageIO.read(new File("imagens/galinha2.png")); } catch (Exception e) {}
        try { henLeftImage = ImageIO.read(new File("imagens/galinha.png")); } catch (Exception e) {}
        try { fastHenRightImage = ImageIO.read(new File("imagens/galinha-rapida2.png")); } catch (Exception e) {}
        try { fastHenLeftImage = ImageIO.read(new File("imagens/galinha-rapida.png")); } catch (Exception e) {}
        try { giantRoosterImage = ImageIO.read(new File("imagens/galo-gigante.png")); } catch (Exception e) {}
        try { featherMachineImage = ImageIO.read(new File("imagens/maquina.png")); } catch (Exception e) {}
        try { cornImage = ImageIO.read(new File("imagens/milho.png")); } catch (Exception e) {}
        try { featherImage = ImageIO.read(new File("imagens/pena.png")); } catch (Exception e) {}
        try { cageImage = ImageIO.read(new File("imagens/gaiola.png")); } catch (Exception e) {} // Novo: carrega a imagem da gaiola
    }

    private int sx(double x) { return (int) (x * scaleX); }
    private int sy(double y) { return (int) (y * scaleY); }

    private int[] getOpponentDimensions(OpponentType type) {
        return switch (type) {
            case COMMON_HEN -> new int[]{35, 50};
            case FAST_HEN -> new int[]{35, 50};
            case GIANT_ROOSTER -> new int[]{70, 70};
            case FEATHER_MACHINE -> new int[]{35, 35};
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        scaleX = getWidth() / (double) BASE_WIDTH;
        scaleY = getHeight() / (double) BASE_HEIGHT;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (backgroundImage != null)
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        else {
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }

        Level level = engine.getCurrentLevel();

        Map<Double, List<double[]>> platformEdges = level.getPlatformEdges();
        for (Map.Entry<Double, List<double[]>> entry : platformEdges.entrySet()) {
            int y = sy(entry.getKey());
            for (double[] edge : entry.getValue()) {
                int left = sx(edge[0]), right = sx(edge[1]);
                int blockW = sx(40), blockH = sy(12);
                for (int x = left; x < right; x += blockW) {
                    int w = Math.min(blockW, right - x);
                    if (platformImage != null) {
                        g2d.drawImage(platformImage, x, y - blockH / 2, x + w, y - blockH / 2 + blockH,
                                0, 0, platformImage.getWidth(), platformImage.getHeight(), null);
                    } else {
                        g2d.setColor(new Color(0, 180, 0));
                        g2d.fillRect(x, y - blockH / 2, w, blockH);
                        g2d.setColor(Color.BLACK);
                        g2d.drawRect(x, y - blockH / 2, w, blockH);
                    }
                }
            }
        }

        for (Level.Ladder ladder : level.getLaddersRange()) {
            int x = sx(ladder.x), y0 = sy(ladder.yStart), y1 = sy(ladder.yEnd);
            int w = sx(18), spacing = sy(18);
            g2d.setColor(new Color(180, 120, 40));
            g2d.setStroke(new BasicStroke(Math.max(1, sx(4))));
            g2d.drawLine(x - w / 2, y0, x - w / 2, y1);
            g2d.drawLine(x + w / 2, y0, x + w / 2, y1);
            g2d.setStroke(new BasicStroke(Math.max(1, sx(3))));
            for (int y = y0; y <= y1; y += spacing)
                g2d.drawLine(x - w / 2, y, x + w / 2, y);
        }

        for (GameObject obj : engine.getGameObjects()) {
            if (obj instanceof Egg egg && !egg.isCollected() && eggImage != null) {
                int cx = sx(egg.getPosition().getX());
                int cy = sy(egg.getPosition().getY());
                g2d.drawImage(eggImage,
                        cx - sx(EGG_DRAW_WIDTH / 2.0),
                        cy - sy(EGG_DRAW_HEIGHT) -2,
                        sx(EGG_DRAW_WIDTH),
                        sy(EGG_DRAW_HEIGHT),
                        null);
            }
        }

        for (GameObject obj : engine.getGameObjects()) {
            if (obj instanceof Corn corn && !corn.isCollected()) {
                int cx = sx(corn.getPosition().getX()), cy = sy(corn.getPosition().getY());
                int wC = sx(20), hC = sy(30), y = cy - hC -2;
                if (cornImage != null) {
                    g2d.drawImage(cornImage, cx - wC / 2, y, wC, hC, null);
                }
            }
        }

        for (GameObject obj : engine.getGameObjects()) {
            if (obj instanceof Feather feather) {
                int fx = sx(feather.getPosition().getX()), fy = sy(feather.getPosition().getY());
                int fw = sx(35), fh = sy(20);
                if (featherImage != null) {
                    g2d.drawImage(featherImage, fx - fw / 2, fy - fh - 5, fw, fh, null);
                }
            }
        }

        for (GameObject obj : engine.getGameObjects()) {
            if (obj instanceof Opponent opponent) {
                OpponentType type = opponent.getType();
                BufferedImage image = switch (type) {
                    case COMMON_HEN -> (opponent.getDirection() == Direction.RIGHT ? henRightImage : henLeftImage);
                    case FAST_HEN -> (opponent.getDirection() == Direction.RIGHT ? fastHenRightImage : fastHenLeftImage);
                    case GIANT_ROOSTER -> giantRoosterImage;
                    case FEATHER_MACHINE -> featherMachineImage;
                };
                int[] dim = getOpponentDimensions(type);
                int ox = sx(opponent.getPosition().getX());
                int oy = sy(opponent.getPosition().getY()) - 5;
                int ow = sx(dim[0]), oh = sy(dim[1]);
                if (image != null) {
                    g2d.drawImage(image, ox - ow / 2, oy - oh, ow, oh, null);
                } else {
                    g2d.setColor(Color.MAGENTA);
                    g2d.fillRect(ox - ow / 2, oy - oh, ow, oh);
                }

                // Desenhar a gaiola se for um Galo Gigante e a gaiola estiver visível
                if (type == OpponentType.GIANT_ROOSTER && opponent.getBehaviour() instanceof GiantRoosterBehaviour) {
                    GiantRoosterBehaviour behaviour = (GiantRoosterBehaviour) opponent.getBehaviour();
                    if (behaviour.isCageVisible() && cageImage != null) {
                        int cw = sx(170), ch = sy(170); // Ajuste o tamanho da gaiola para coincidir com o Galo Gigante
                        g2d.drawImage(cageImage, ox - cw / 2, oy - ch + 50 , cw, ch, null);
                    }
                }
            }
        }

        Player player = engine.getPlayer();
        int px = sx(player.getPosition().getX()), py = sy(player.getPosition().getY());
        int playerW = sx(PLAYER_DRAW_WIDTH), playerH = sy(PLAYER_DRAW_HEIGHT);
        BufferedImage playerImg = switch (player.getDirection()) {
            case LEFT -> playerImageLeft;
            case RIGHT -> playerImageRight;
            default -> playerImageRight;
        };
        if (playerImg != null) {
            g2d.drawImage(playerImg,
                    px - playerW / 2,
                    py - playerH + 7,
                    playerW,
                    playerH,
                    null);
        }

        Font hud;
        try {
            hud = new Font("OCR-A", Font.BOLD, sx(16));
            if (!hud.getFamily().equals("OCR-A")) hud = new Font("Courier New", Font.BOLD, sx(16));
        } catch (Exception e) {
            hud = new Font("Courier New", Font.BOLD, sx(16));
        }
        g2d.setFont(hud);
        g2d.setColor(Color.YELLOW);
        g2d.drawString("SCORE: " + engine.getScore(), sx(10), sy(20));
        g2d.drawString("LIVES: " + player.getLives(), sx(150), sy(20));
        g2d.drawString(String.format("LEVEL: %02d", engine.getCurrentLevel().getLevelNumber()), sx(300), sy(20));
        g2d.drawString("CYCLE: " + engine.getCycleCount(), sx(450), sy(20));
        g2d.drawString("TIME: " + String.format("%.0f", engine.getTimeRemaining()), sx(900), sy(20));

        if (engine.getState() != GameState.RUNNING) {
            try {
                hud = new Font("OCR-A", Font.BOLD, sx(28));
                if (!hud.getFamily().equals("OCR-A")) hud = new Font("Courier New", Font.BOLD, sx(28));
            } catch (Exception e) {
                hud = new Font("Courier New", Font.BOLD, sx(28));
            }
            g2d.setFont(hud);
            g2d.setColor(Color.RED);
            String msg = engine.getState() == GameState.DEATH
                    ? "GAME OVER! NO LIVES REMAINING."
                    : engine.getEggsCollected() == 12
                    ? "VICTORY! ALL EGGS COLLECTED!"
                    : "GAME OVER! TIME RAN OUT.";
            int mw = g2d.getFontMetrics().stringWidth(msg);
            g2d.drawString(msg, (getWidth() - mw) / 2, getHeight() / 2);

            try {
                hud = new Font("OCR-A", Font.BOLD, sx(18));
                if (!hud.getFamily().equals("OCR-A")) hud = new Font("Courier New", Font.BOLD, sx(18));
            } catch (Exception e) {
                hud = new Font("Courier New", Font.BOLD, sx(18));
            }
            g2d.setFont(hud);
            g2d.setColor(Color.YELLOW);
            g2d.drawString("FINAL SCORE: " + engine.getScore(), sx(200), sy(340));
            g2d.drawString("PRESS Q TO QUIT", sx(200), sy(360));
            g2d.drawString("PRESS R TO RESTART", sx(200), sy(380));
            g2d.setColor(Color.CYAN);
            g2d.drawString("BEST 5 SCORES:", sx(200), sy(410));
            int idx = 1;
            for (ScoreEntry entry : engine.getScoreboard().getScores()) {
                if (idx > 5) break;
                String line = idx + ". " + entry.getScore() + " pts (Levels: " + entry.getLevels() + ")";
                g2d.drawString(line, sx(200), sy(410 + idx * 20));
                idx++;
            }
        }
    }
}