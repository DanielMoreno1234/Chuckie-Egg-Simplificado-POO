/**
 * Comportamento específico para galinhas rápidas no jogo.
 * Controla movimento horizontal, subida/descida de escadas e queda ao sair no meio da escada.
 * A galinha sai da escada ao subir até o topo, descer até uma plataforma ou cair se sair no meio.
 *
 * @author Grupo P4g1
 * @version 2025-05-26
 * @inv random != null
 */
class FastHenBehaviour implements IBehaviour {
    private double direction = 1;
    private boolean onLadder = false;
    private boolean goingUp = false;
    private boolean isFalling = false;
    private double fallStartX;
    private final CustomRandomGenerator random;
    private Level.Ladder lastUsedLadder = null;
    private static final double FALL_SPEED = 450.0; // Igual ao jogador
    private static final double PLATFORM_OFFSET = 10.0; // Igual ao jogador

    /**
     * Construtor da classe FastHenBehaviour.
     *
     * @param random Gerador de números aleatórios (não pode ser null)
     * @inv random != null
     */
    public FastHenBehaviour(CustomRandomGenerator random) {
        this.random = random;
    }

    /**
     * Atualiza a posição do oponente e verifica colisões com o jogador.
     * Inclui lógica de escadas e queda idêntica à do jogador ao sair no meio.
     *
     * @param opponent Oponente a ser atualizado (galinha rápida)
     * @param deltaTime Tempo decorrido desde a última atualização
     * @post A posição do oponente é atualizada e o jogador pode perder 1 vida se for atravessado
     */
    @Override
    public void updateOpponent(Opponent opponent, double deltaTime) {
        Level level = opponent.getLevel();
        Position pos = opponent.getPosition();
        Player player = opponent.getGameEngine().getPlayer();

        double speed = 15.0;
        double oldX = pos.getX();
        double newX = oldX;
        double newY = pos.getY();

        if (!onLadder && !isFalling) {
            newX = oldX + direction * speed;
            double platformY = getCurrentPlatformY(level, pos.getY());
            double left = level.getPlatformLeftEdge(platformY);
            double right = level.getPlatformRightEdge(platformY);

            if (newX < left || newX > right) {
                direction *= -1;
                newX = oldX + direction * speed;
            }

            // Movimento interpolado com verificação de colisão
            double step = (newX > oldX) ? 1.0 : -1.0;
            boolean playerHit = false;

            for (double x = oldX; (step > 0 ? x <= newX : x >= newX); x += step) {
                pos.setX(x);
                opponent.updateCollisionArea();
                if (!playerHit && opponent.getCollisionArea().intersects(player.getCollisionArea())) {
                    player.decrementLives(1);
                    playerHit = true;
                }
            }

            pos.setX(newX);
            pos.setY(platformY); // Alinhar com a plataforma

            // Verificar entrada em escada
            if (isNearOrOnLadder(level, newX, newY) && lastUsedLadder == null) {
                onLadder = true;
                goingUp = random.getRandomInt(0, 1) == 0;
                lastUsedLadder = getNearestLadder(level, newX, newY);
            }
        } else if (onLadder) {
            double[] range = getLadderRange(level, pos.getX(), newY);
            if (range != null) {
                double yTop = range[0];
                double yBottom = range[1];

                // Movimento na escada
                if (goingUp && newY > yTop) {
                    newY -= 10.0 * deltaTime * 30;
                } else if (!goingUp && newY < yBottom) {
                    newY += 10.0 * deltaTime * 30;
                    // Verificar se a base toca uma plataforma
                    double baseY = newY + opponent.getHeight();
                    double platformY = getPlatformBelow(level, baseY);
                    if (platformY != -1 && baseY >= platformY) {
                        newY = platformY - opponent.getHeight() + PLATFORM_OFFSET;
                        onLadder = false;
                        lastUsedLadder = null;
                    }
                } else {
                    // Sair da escada ao atingir o topo
                    if (goingUp && newY <= yTop) {
                        newY = yTop;
                        onLadder = false;
                        lastUsedLadder = null;
                        newY = getCurrentPlatformY(level, newY);
                    }
                }

                // Verificar colisão com o jogador durante movimento vertical
                double oldY = pos.getY();
                double stepY = (newY >= oldY) ? 1.0 : -1.0;
                boolean playerHit = false;
                for (double y = oldY; (stepY > 0 ? y <= newY : y >= newY); y += stepY) {
                    pos.setY(y);
                    opponent.updateCollisionArea();
                    if (!playerHit && opponent.getCollisionArea().intersects(player.getCollisionArea())) {
                        player.decrementLives(1);
                        playerHit = true;
                    }
                }
            } else {
                // Sair da escada no meio, iniciar queda
                onLadder = false;
                lastUsedLadder = null;
                if (!isOnPlatform(level, newX, newY)) {
                    isFalling = true;
                    fallStartX = newX;
                } else {
                    newY = getCurrentPlatformY(level, newY);
                }
            }

            pos.setY(newY);
        }

        if (isFalling) {
            newY += FALL_SPEED * deltaTime;
            if (isOnPlatform(level, newX, newY)) {
                double closestPlatformY = 900.0;
                double minDelta = Double.MAX_VALUE;
                for (Double platformY : level.getPlatformEdges().keySet()) {
                    if (platformY >= newY + opponent.getHeight() - PLATFORM_OFFSET - 10 && platformY <= newY + opponent.getHeight() - PLATFORM_OFFSET + 10) {
                        double left = level.getPlatformLeftEdge(platformY);
                        double right = level.getPlatformRightEdge(platformY);
                        if (newX >= left && newX <= right) {
                            double delta = Math.abs(platformY - (newY + opponent.getHeight() - PLATFORM_OFFSET));
                            if (delta < minDelta) {
                                minDelta = delta;
                                closestPlatformY = platformY;
                            }
                        }
                    }
                }
                newY = closestPlatformY - opponent.getHeight() + PLATFORM_OFFSET;
                isFalling = false;
            } else if (isNearOrOnLadder(level, newX, newY)) {
                double closestLadderX = newX;
                double closestLadderY = newY;
                double minDelta = Double.MAX_VALUE;
                for (Level.Ladder ladder : level.getLaddersRange()) {
                    if (Math.abs(ladder.x - newX) < 10 && newY >= ladder.yStart && newY <= ladder.yEnd) {
                        double delta = Math.abs(ladder.x - newX);
                        if (delta < minDelta) {
                            minDelta = delta;
                            closestLadderX = ladder.x;
                            closestLadderY = Math.max(ladder.yStart, Math.min(ladder.yEnd, newY));
                        }
                    }
                }
                newX = closestLadderX;
                newY = closestLadderY;
                isFalling = false;
                onLadder = true;
                lastUsedLadder = getNearestLadder(level, newX, newY);
            } else if (newY + opponent.getHeight() - PLATFORM_OFFSET >= 900.0) {
                newY = 900.0 - opponent.getHeight() + PLATFORM_OFFSET;
                isFalling = false;
            }

            pos.setX(newX);
            pos.setY(newY);
        }

        opponent.updateCollisionArea();
    }

    /**
     * Verifica se a galinha está próxima ou sobre uma escada.
     *
     * @param level Nível atual
     * @param x Posição X da galinha
     * @param y Posição Y da galinha
     * @return true se está próxima ou sobre uma escada, false caso contrário
     */
    private boolean isNearOrOnLadder(Level level, double x, double y) {
        for (Level.Ladder ladder : level.getLaddersRange()) {
            double yTop = Math.min(ladder.yStart, ladder.yEnd);
            double yBottom = Math.max(ladder.yStart, ladder.yEnd);
            boolean nearX = Math.abs(ladder.x - x) < 10;
            boolean betweenY = y + 15.0 > yTop - 50 && y < yBottom + 50;
            if (nearX && betweenY) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtém o intervalo [yTop, yBottom] da escada mais próxima.
     *
     * @param level Nível atual
     * @param x Posição X da galinha
     * @param y Posição Y da galinha
     * @return Array com [yTop, yBottom] ou null se não encontrar escada
     */
    private double[] getLadderRange(Level level, double x, double y) {
        for (Level.Ladder ladder : level.getLaddersRange()) {
            double yTop = Math.min(ladder.yStart, ladder.yEnd);
            double yBottom = Math.max(ladder.yStart, ladder.yEnd);
            boolean nearX = Math.abs(ladder.x - x) < 10;
            boolean betweenY = y + 15.0 > yTop - 50 && y < yBottom + 50;
            if (nearX && betweenY) {
                return new double[]{yTop, yBottom};
            }
        }
        return null;
    }

    /**
     * Obtém a escada mais próxima da posição atual.
     *
     * @param level Nível atual
     * @param x Posição X da galinha
     * @param y Posição Y da galinha
     * @return A escada mais próxima ou null se nenhuma for encontrada
     */
    private Level.Ladder getNearestLadder(Level level, double x, double y) {
        Level.Ladder nearest = null;
        double minDelta = Double.MAX_VALUE;
        for (Level.Ladder ladder : level.getLaddersRange()) {
            double yTop = Math.min(ladder.yStart, ladder.yEnd);
            double yBottom = Math.max(ladder.yStart, ladder.yEnd);
            if (Math.abs(ladder.x - x) < 10 && y + 15.0 > yTop - 50 && y < yBottom + 50) {
                double delta = Math.abs(ladder.x - x);
                if (delta < minDelta) {
                    minDelta = delta;
                    nearest = ladder;
                }
            }
        }
        return nearest;
    }

    /**
     * Verifica se a galinha está sobre uma plataforma.
     *
     * @param level Nível atual
     * @param x Posição X da galinha
     * @param y Posição Y da galinha
     * @return true se está sobre uma plataforma, false caso contrário
     */
    private boolean isOnPlatform(Level level, double x, double y) {
        for (Double platformY : level.getPlatformEdges().keySet()) {
            if (Math.abs(platformY - (y + 15.0 - PLATFORM_OFFSET)) < 15) { // Tolerância igual ao jogador
                double left = level.getPlatformLeftEdge(platformY);
                double right = level.getPlatformRightEdge(platformY);
                if (x >= left && x <= right) return true;
            }
        }
        return false;
    }

    /**
     * Obtém a coordenada Y da plataforma mais próxima da posição atual.
     *
     * @param level Nível atual
     * @param y Posição Y do oponente
     * @return A coordenada Y da plataforma mais próxima ou a coordenada atual se nenhuma for encontrada
     */
    private double getCurrentPlatformY(Level level, double y) {
        double closestPlatformY = y;
        double minDistance = Double.MAX_VALUE;

        for (double platformY : level.getPlatformEdges().keySet()) {
            double distance = Math.abs(y - platformY);
            if (distance < minDistance && distance < 15.0) {
                minDistance = distance;
                closestPlatformY = platformY;
            }
        }
        return closestPlatformY;
    }

    /**
     * Obtém a coordenada Y da plataforma imediatamente abaixo da posição fornecida.
     *
     * @param level Nível atual
     * @param baseY Posição Y da base do oponente (position.getY() + height)
     * @return A coordenada Y da plataforma abaixo ou -1 se nenhuma for encontrada
     */
    private double getPlatformBelow(Level level, double baseY) {
        double closestPlatformY = -1;
        for (double platformY : level.getPlatformEdges().keySet()) {
            if (baseY <= platformY && (closestPlatformY == -1 || platformY < closestPlatformY)) {
                closestPlatformY = platformY;
            }
        }
        return closestPlatformY;
    }
}