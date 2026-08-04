import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Motor principal do jogo Chuckie Egg Simplificado.
 * Responsável por gerir o ciclo de jogo, atualização dos objetos e estados do jogo.
 * Gera níveis, objetos, atualiza o progresso e avalia condições de fim de jogo.
 * Garante separação entre modelo e interface para futura integração com GUI.
 * @author Grupo P4g1
 * @version 10-05-2025
 * @inv gameObjects não pode ser null
 * @inv random não pode ser null
 */
public class GameEngine {
    private List<GameObject> gameObjects;
    private Player player;
    private ProgressTracker progressTracker;
    private Scoreboard scoreboard;
    private GameState state;
    private int currentLevelNumber;
    private Level currentLevel;
    private CustomRandomGenerator random;
    private double initialTime;
    private int totalAvailableCorns;
    private int cycleCount; // Contador de ciclos

    /**
     * Construtor da classe GameEngine.
     * @param opponentType Tipo de oponente para o nível inicial
     */
    public GameEngine(OpponentType opponentType) {
        this.gameObjects = new ArrayList<>();
        this.scoreboard = new Scoreboard();
        this.state = GameState.RUNNING;
        this.currentLevelNumber = 1;
        this.cycleCount = 1; // Inicia no primeiro ciclo
        this.random = new DefaultRandomGenerator();
        initializeLevel(opponentType);
    }

    /**
     * Método auxiliar para colocar oponentes aleatoriamente em plataformas.
     * @param type Tipo de oponente
     * @param speed Velocidade do oponente
     * @param behaviour Comportamento do oponente
     */
    private void placeRandomOpponent(OpponentType type, double speed, IBehaviour behaviour) {
        List<Double> ys = new ArrayList<>(currentLevel.getPlatformEdges().keySet());
        ys.sort(Double::compareTo); // ys[0] é a plataforma mais baixa
        int maxAttempts = 100;
        boolean placed = false;
        while (!placed && maxAttempts-- > 0) {
            // Escolher uma plataforma aleatoriamente
            int platformIndex = (int)(random.nextDouble() * ys.size());
            double y = ys.get(platformIndex);
            double left = currentLevel.getPlatformLeftEdge(y);
            double right = currentLevel.getPlatformRightEdge(y);
            double x = left + (right - left) * random.nextDouble();
            int yInt = (int) Math.round(y);

            // Verificar se a posição é válida (sem sobreposição)
            boolean validPosition = true;
            for (GameObject obj : gameObjects) {
                if (Math.abs(obj.getPosition().getY() - yInt) < 1.0 &&
                        Math.abs(obj.getPosition().getX() - x) < 30.0) {
                    validPosition = false;
                    break;
                }
            }

            if (validPosition) {
                gameObjects.add(new Opponent(x, y - opponentHeight() + platformOffset() - 6, type, speed, behaviour, this, currentLevel));
                placed = true;
            }
        }
    }

    /**
     * Inicializa um novo nível com todos os objetos necessários.
     * @param opponentType Tipo de oponente para o nível
     */
    private void initializeLevel(OpponentType opponentType) {
        gameObjects.clear();
        totalAvailableCorns = 0;
        currentLevel = new Level(currentLevelNumber);

        switch (currentLevelNumber) {
            default -> initialTime = 1000;
        }

        int previousScore = progressTracker != null ? progressTracker.getScore() : 0;
        progressTracker = new ProgressTracker(this, initialTime, previousScore);

        // Encontrar a plataforma mais baixa (maior Y)
        double lowestPlatformY = getLowestPlatformY(currentLevel);
        double leftEdge = currentLevel.getPlatformLeftEdge(lowestPlatformY);

        // Jogador inicia na plataforma mais baixa
        player = new Player(leftEdge + 10.0, lowestPlatformY - playerHeight() + platformOffset(), this, currentLevel);
        gameObjects.add(player);

        List<Double> platformHeights = new ArrayList<>(currentLevel.getPlatformEdges().keySet());

        int eggsPerPlatform = 12 / platformHeights.size();
        int eggCounter = 0;
        Map<Double, List<double[]>> platformEdges = currentLevel.getPlatformEdges();
        for (Map.Entry<Double, List<double[]>> entry : platformEdges.entrySet()) {
            Double y = entry.getKey();
            List<double[]> edgesList = entry.getValue();
            for (double[] edge : edgesList) {
                double left = edge[0];
                double right = edge[1];
                for (int i = 0; i < eggsPerPlatform; i++) {
                    double x = left + (right - left) * (i + 1) / (eggsPerPlatform + 1);
                    gameObjects.add(new Egg(x, y, this, currentLevel));
                    eggCounter++;
                }
            }
        }

        for (int i = eggCounter; i < 12; i++) {
            double y = platformHeights.get(i % platformHeights.size());
            double left = currentLevel.getPlatformLeftEdge(y);
            double right = currentLevel.getPlatformRightEdge(y);
            double x = left + (right - left) * (i % eggsPerPlatform + 1) / (eggsPerPlatform + 1);
            gameObjects.add(new Egg(x, y, this, currentLevel));
        }

        int placedCorns = 0;
        int totalCorns = 8;
        int maxAttempts = 1000;

        while (placedCorns < totalCorns && maxAttempts-- > 0) {
            for (Double y : platformHeights) {
                if (placedCorns >= totalCorns) break;

                double left = currentLevel.getPlatformLeftEdge(y);
                double right = currentLevel.getPlatformRightEdge(y);

                int x;
                int yInt = (int) Math.round(y);
                int tries = 0;
                boolean validPosition;

                do {
                    x = (int) Math.round(left + (right - left) * random.nextDouble());
                    validPosition = true;

                    for (GameObject obj : gameObjects) {
                        if (Math.abs(obj.getPosition().getY() - yInt) < 1.0 &&
                                Math.abs(obj.getPosition().getX() - x) < 30.0) {
                            validPosition = false;
                            break;
                        }
                    }

                    tries++;
                } while (!validPosition && tries < 100);

                if (validPosition) {
                    Corn corn = new Corn(x, yInt, this, currentLevel, random);
                    gameObjects.add(corn);
                    totalAvailableCorns++;
                    placedCorns++;
                }
            }
        }

        List<Double> ys = new ArrayList<>(platformHeights);
        ys.sort(Double::compareTo); // ys[0] é a plataforma mais baixa
        int extraOpponents = (cycleCount - 1); // Adiciona 1 oponente extra por ciclo após o primeiro

        if (currentLevelNumber == 1) {
            gameObjects.add(new Opponent(200, 900 - opponentHeight() + platformOffset()-6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(400, 600 - opponentHeight() + platformOffset() -6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(50.0, 100.0, OpponentType.GIANT_ROOSTER, 200.0, new GiantRoosterBehaviour(500), this, currentLevel));
            if (cycleCount > 1) {
                for (int i = 0; i < extraOpponents; i++) {
                    placeRandomOpponent(OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random));
                }
            } else {
                for (int i = 0; i < extraOpponents; i++) {
                    double y = ys.get(i % ys.size());
                    gameObjects.add(new Opponent(300 + i * 100, y - opponentHeight() + platformOffset() - 6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
                }
            }
        } else if (currentLevelNumber == 2) {
            gameObjects.add(new Opponent(400, 900 - opponentHeight() + platformOffset() -6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(400, 300 - opponentHeight() + platformOffset() -6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(950, 600 - opponentHeight() + platformOffset() - 6, OpponentType.FEATHER_MACHINE, 0.0, new FeatherMachineBehaviour(), this, currentLevel));
            gameObjects.add(new Opponent(50, 100.0, OpponentType.GIANT_ROOSTER, 200.0, new GiantRoosterBehaviour(500), this, currentLevel));
            if (cycleCount > 1) {
                for (int i = 0; i < extraOpponents; i++) {
                    placeRandomOpponent(OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random));
                }
            } else {
                for (int i = 0; i < extraOpponents; i++) {
                    double y = ys.get(i % ys.size());
                    gameObjects.add(new Opponent(350 + i * 100, y - opponentHeight() + platformOffset() - 6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
                }
            }
        } else if (currentLevelNumber == 3) {
            gameObjects.add(new Opponent(200, ys.get(0) - opponentHeight() + platformOffset()-6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(400, ys.get(1) - opponentHeight() + platformOffset()-6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(600, ys.get(2) - opponentHeight() + platformOffset() -6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(900, ys.get(3) - opponentHeight() + platformOffset()-6, OpponentType.FEATHER_MACHINE, 0.0, new FeatherMachineBehaviour(), this, currentLevel));
            gameObjects.add(new Opponent(50, 100.0, OpponentType.GIANT_ROOSTER, 200.0, new GiantRoosterBehaviour(500), this, currentLevel));
            if (cycleCount > 1) {
                for (int i = 0; i < extraOpponents; i++) {
                    placeRandomOpponent(OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random));
                }
            } else {
                for (int i = 0; i < extraOpponents; i++) {
                    double y = ys.get(i % ys.size());
                    gameObjects.add(new Opponent(450 + i * 100, y - opponentHeight() + platformOffset() - 6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
                }
            }
        } else if (currentLevelNumber == 4) {
            gameObjects.add(new Opponent(500, ys.get(0) - opponentHeight() + platformOffset() -6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(400, ys.get(3) - opponentHeight() + platformOffset() -6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(300, ys.get(2) - opponentHeight() + platformOffset() -6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(840, ys.get(1) - opponentHeight() + platformOffset() -6, OpponentType.FEATHER_MACHINE, 0.0, new FeatherMachineBehaviour(), this, currentLevel));
            gameObjects.add(new Opponent(950, ys.get(4) - opponentHeight() + platformOffset() -6, OpponentType.FEATHER_MACHINE, 0.0, new FeatherMachineBehaviour(), this, currentLevel));
            gameObjects.add(new Opponent(50, 100.0, OpponentType.GIANT_ROOSTER, 200.0, new GiantRoosterBehaviour(500), this, currentLevel));
            if (cycleCount > 1) {
                for (int i = 0; i < extraOpponents; i++) {
                    placeRandomOpponent(OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random));
                }
            } else {
                for (int i = 0; i < extraOpponents; i++) {
                    double y = ys.get(i % ys.size());
                    gameObjects.add(new Opponent(500 + i * 100, y - opponentHeight() + platformOffset() - 6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
                }
            }
        } else if (currentLevelNumber == 5) {
            gameObjects.add(new Opponent(500, ys.get(6) - opponentHeight() + platformOffset() -6, OpponentType.COMMON_HEN, 1.0, new HorizontalPatrolBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(400, ys.get(7) - opponentHeight() + platformOffset() -6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(800, ys.get(3) - opponentHeight() + platformOffset() -6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(200, ys.get(2) - opponentHeight() + platformOffset() -6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
            gameObjects.add(new Opponent(350, ys.get(4) - opponentHeight() + platformOffset() -6, OpponentType.FEATHER_MACHINE, 0.0, new FeatherMachineBehaviour(), this, currentLevel));
            gameObjects.add(new Opponent(900, ys.get(5) - opponentHeight() + platformOffset() -6, OpponentType.FEATHER_MACHINE, 0.0, new FeatherMachineBehaviour(), this, currentLevel));
            gameObjects.add(new Opponent(50, 100.0, OpponentType.GIANT_ROOSTER, 200.0, new GiantRoosterBehaviour(500), this, currentLevel));
            if (cycleCount > 1) {
                for (int i = 0; i < extraOpponents; i++) {
                    placeRandomOpponent(OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random));
                }
            } else {
                for (int i = 0; i < extraOpponents; i++) {
                    double y = ys.get(i % ys.size());
                    gameObjects.add(new Opponent(600 + i * 100, y - opponentHeight() + platformOffset() - 6, OpponentType.FAST_HEN, 1.5, new FastHenBehaviour(random), this, currentLevel));
                }
            }
        }
    }

    // Utilitário: devolve o Y da plataforma mais baixa (maior Y)
    private double getLowestPlatformY(Level level) {
        double maxY = -1;
        for (Double y : level.getPlatformEdges().keySet()) {
            if (y > maxY) maxY = y;
        }
        return maxY >= 0 ? maxY : 900.0;
    }

    // Utilitário: devolve o Y da segunda plataforma mais baixa (segundo maior Y)
    private double getSecondLowestPlatformY(Level level) {
        List<Double> ys = new ArrayList<>(level.getPlatformEdges().keySet());
        ys.sort((a, b) -> Double.compare(b, a)); // decrescente
        return ys.size() > 1 ? ys.get(1) : getLowestPlatformY(level);
    }

    // Utilitário: altura do player (igual ao construtor Player)
    private double playerHeight() {
        return 24.0;
    }

    // Utilitário: altura do oponente (igual ao construtor Opponent)
    private double opponentHeight() {
        return 1.0;
    }

    // Utilitário: offset da plataforma (igual ao Player)
    private double platformOffset() {
        return 10.0;
    }

    /**
     * Define o estado atual do jogo.
     * @param state Novo estado do jogo
     */
    public void setState(GameState state) {
        this.state = state;
        if (state == GameState.DEATH || state == GameState.GAME_OVER) {
            scoreboard.addScore(progressTracker.getScore(), currentLevelNumber - 1);
            scoreboard.trimToLast(5);
        }
    }

    /**
     * Obtém o estado atual do jogo.
     * @return Estado do jogo
     */
    public GameState getState() { return state; }

    /**
     * Obtém o placar de pontuações.
     * @return Instância do Scoreboard
     */
    public Scoreboard getScoreboard() { return scoreboard; }

    /**
     * Obtém o jogador.
     * @return Instância do Player
     */
    public Player getPlayer() { return player; }

    /**
     * Obtém o nível atual.
     * @return Instância do Level atual
     */
    public Level getCurrentLevel() { return currentLevel; }

    /**
     * Notifica o motor do jogo sobre um evento de progresso.
     * @param event Tipo de evento ocorrido
     * @param value Valor associado ao evento
     */
    public void notifyProgress(EventType event, int value) {
        progressTracker.notifyEvent(event, value);
    }

    /**
     * Adiciona um novo objeto ao jogo.
     * @param obj Objeto a ser adicionado
     */
    public void addGameObject(GameObject obj) {
        gameObjects.add(obj);
    }

    /**
     * Remove um objeto do jogo.
     * @param obj Objeto a ser removido
     */
    public void removeGameObject(GameObject obj) {
        gameObjects.remove(obj);
    }

    /**
     * Obtém todos os objetos do jogo.
     * @return Lista de objetos do jogo
     */
    public List<GameObject> getGameObjects() {
        return new ArrayList<>(gameObjects);
    }

    /**
     * Atualiza o estado do jogo com base no tempo decorrido.
     * @param deltaTime Tempo decorrido desde a última atualização
     */
    public void update(double deltaTime) {
        if (state != GameState.RUNNING) return;

        progressTracker.update(deltaTime * 4);

        for (GameObject obj : new ArrayList<>(gameObjects)) {
            obj.update(deltaTime);
        }

        int remainingEggs = 0;
        for (GameObject obj : gameObjects) {
            if (obj instanceof Egg e && !e.isCollected()) {
                remainingEggs++;
            }
        }

        if (remainingEggs == 0 && state == GameState.RUNNING) {
            int bonus = (int) progressTracker.getTimeRemaining();
            notifyProgress(EventType.TIME_BONUS, bonus);
            if (currentLevelNumber < 5) {
                currentLevelNumber++;
                initializeLevel(OpponentType.COMMON_HEN);
            } else {
                cycleCount++;
                currentLevelNumber = 1;
                initializeLevel(OpponentType.COMMON_HEN);
            }
        }

        if (progressTracker.getTimeRemaining() <= 0 && state == GameState.RUNNING) {
            setState(GameState.DEATH);
        }
    }

    /**
     * Verifica se existe ficheiro para o próximo nível.
     */
    private boolean hasNextLevelFile(int levelNumber) {
        String filename = "levels/level" + levelNumber + ".txt";
        java.io.File file = new java.io.File(filename);
        return file.exists();
    }

    /**
     * Define a direção do jogador.
     * @param dir Direção a ser definida
     */
    public void setPlayerDirection(Direction dir) {
        player.setDirection(dir);
    }

    /**
     * Faz o jogador saltar.
     */
    public void playerJump() {
        player.jump();
    }

    /**
     * Obtém a pontuação atual.
     * @return Pontuação atual
     */
    public int getScore() { return progressTracker.getScore(); }

    /**
     * Obtém o número de vidas restantes do jogador.
     * @return Número de vidas
     */
    public int getLives() { return player.getLives(); }

    /**
     * Obtém o número de ovos recolhidos.
     * @return Número de ovos recolhidos
     */
    public int getEggsCollected() { return progressTracker.getEggsCollected(); }

    /**
     * Obtém o número de milhos recolhidos.
     * @return Número de milhos recolhidos
     */
    public int getCornsCollected() { return progressTracker.getCornsCollected(); }

    /**
     * Obtém o número total de milhos disponíveis no nível.
     * @return Total de milhos disponíveis
     */
    public int getTotalCorns() { return totalAvailableCorns; }

    /**
     * Reduz o contador de milhos disponíveis.
     */
    public void decreaseAvailableCorns() {
        totalAvailableCorns--;
    }

    /**
     * Obtém o tempo restante no nível atual.
     * @return Tempo restante em segundos
     */
    public double getTimeRemaining() {
        return progressTracker.getTimeRemaining();
    }

    /**
     * Reinicia o jogo do início.
     */
    public void restartGame() {
        this.state = GameState.RUNNING;
        this.currentLevelNumber = 1;
        this.cycleCount = 1; // Reinicia o ciclo
        this.progressTracker = null;
        initializeLevel(OpponentType.COMMON_HEN);
    }

    /**
     * Obtém o número do ciclo atual.
     * @return Número do ciclo
     */
    public int getCycleCount() {
        return cycleCount;
    }
}