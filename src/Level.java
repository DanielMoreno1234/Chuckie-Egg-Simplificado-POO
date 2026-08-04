// Level.java
import java.io.*;
import java.util.*;

/**
 * Representa um nível do jogo, contendo plataformas, escadas e dimensões do ecrã.
 * Agora lê a configuração de ficheiros externos.
 */
class Level {
    private int levelNumber;
    private double screenWidth = 1000;
    private double screenHeight = 1000;
    private List<Platform> platforms;
    private List<Ladder> ladders;

    private static class Platform {
        double y, left, right;

        Platform(double y, double left, double right) {
            this.y = y;
            this.left = left;
            this.right = right;
        }

        // Verifica se uma posição (x, y) está dentro da plataforma
        boolean contains(double x) {
            return x >= left && x <= right;
        }
    }

    public static class Ladder {
        double x;
        double yStart;
        double yEnd;

        Ladder(double x, double yStart, double yEnd) {
            this.x = x;
            this.yStart = yStart + 15;
            this.yEnd = yEnd - 10;
        }
    }

    public Level(int levelNumber) {
        if (levelNumber < 1) throw new IllegalArgumentException("Level number must be positive");
        this.levelNumber = levelNumber;
        this.platforms = new ArrayList<>();
        this.ladders = new ArrayList<>();
        loadLevelFromFile(levelNumber);
    }

    private void loadLevelFromFile(int levelNumber) {
        String filename = "levels/level" + levelNumber + ".txt";
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts[0].equalsIgnoreCase("PLATFORM") && parts.length == 4) {
                    double y = Double.parseDouble(parts[1]);
                    double left = Double.parseDouble(parts[2]);
                    double right = Double.parseDouble(parts[3]);
                    platforms.add(new Platform(y, left, right));
                } else if (parts[0].equalsIgnoreCase("LADDER") && parts.length == 4) {
                    double x = Double.parseDouble(parts[1]);
                    double yStart = Double.parseDouble(parts[2]);
                    double yEnd = Double.parseDouble(parts[3]);
                    ladders.add(new Ladder(x, yStart, yEnd));
                } else if (parts[0].equalsIgnoreCase("SIZE") && parts.length == 3) {
                    screenWidth = Double.parseDouble(parts[1]);
                    screenHeight = Double.parseDouble(parts[2]);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler ficheiro do nível: " + filename, e);
        }
    }

    public List<Ladder> getLaddersRange() {
        return new ArrayList<>(ladders);
    }

    public List<Position> getLadders() {
        List<Position> ladderPositions = new ArrayList<>();
        for (Ladder ladder : ladders) {
            ladderPositions.add(new Position(ladder.x, (ladder.yStart + ladder.yEnd) / 2));
        }
        return ladderPositions;
    }

    public boolean isNearLadder(double x, double y) {
        for (Ladder ladder : ladders) {
            if (Math.abs(ladder.x - x) < 10 && y >= ladder.yStart && y <= ladder.yEnd) {
                return true;
            }
        }
        return false;
    }

    public double getNearestLadderY(double x, double y) {
        for (Ladder ladder : ladders) {
            if (Math.abs(ladder.x - x) < 10) {
                return Math.max(ladder.yStart, Math.min(ladder.yEnd, y));
            }
        }
        return y;
    }

    /**
     * Verifica se a posição (x, y) está sobre uma plataforma.
     */
    public boolean hitsPlatform(double x, double y) {
        for (Platform platform : platforms) {
            if (Math.abs(platform.y - y) <= 6.0 && platform.contains(x)) {
                return true;
            }
        }
        return false;
    }

    public double getScreenWidth() { return screenWidth; }
    public double getScreenHeight() { return screenHeight; }

    public double getPlatformLeftEdge(double y) {
        for (Platform p : platforms) {
            if (Math.abs(p.y - y) < 10) return p.left;
        }
        return 0.0;
    }

    public double getPlatformRightEdge(double y) {
        for (Platform p : platforms) {
            if (Math.abs(p.y - y) < 10) return p.right;
        }
        return screenWidth;
    }

    public List<Double> getPlatformHeights() {
        Set<Double> heights = new HashSet<>();
        for (Platform p : platforms) heights.add(p.y);
        return new ArrayList<>(heights);
    }

    public Map<Double, List<double[]>> getPlatformEdges() {
        Map<Double, List<double[]>> map = new HashMap<>();
        for (Platform p : platforms) {
            map.computeIfAbsent(p.y, k -> new ArrayList<>()).add(new double[]{p.left, p.right});
        }
        return map;
    }

    /**
     * Retorna o número deste nível.
     */
    public int getLevelNumber() {
        return levelNumber;
    }
}
