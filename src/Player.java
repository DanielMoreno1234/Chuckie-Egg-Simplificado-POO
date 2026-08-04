/**
 * Representa o jogador no jogo, controlando movimento, saltos, quedas e colis천es.
 */
class Player extends GameObject {
    private int lives;
    private Direction direction;
    private Direction moveDirection;
    private boolean isJumping;
    private boolean isFalling;
    private int jumpFrames;
    private double jumpX, jumpY;
    private double fallStartX;
    private static final int JUMP_DURATION = 10;
    private static final double JUMP_HEIGHT = 80.0;
    private static final double HORIZONTAL_SPEED = 250.0;
    private static final double FALL_SPEED = 450.0;
    private static final double PLATFORM_OFFSET = 10.0;

    public Player(double x, double y, GameEngine gameEngine, Level level) {
        super(x, y, 16, 24, gameEngine, level);
        this.lives = 3;
        this.direction = Direction.RIGHT;
        this.moveDirection = Direction.NONE;
    }

    public int getLives() { return lives; }

    public Direction getDirection() { return direction; }

    public void setDirection(Direction dir) {
        if (dir == Direction.LEFT || dir == Direction.RIGHT) {
            this.direction = dir;
        }
        this.moveDirection = dir;
    }

    public void stopMoving() {
        this.moveDirection = Direction.NONE;
    }

    public void jump() {
        if (!isJumping && !isFalling && (isOnPlatform(getPosition().getX(), getPosition().getY()) || getLevel().isNearLadder(getPosition().getX(), getPosition().getY()))) {
            isJumping = true;
            jumpFrames = 0;
            jumpX = getPosition().getX();
            jumpY = getPosition().getY();
        }
    }

    public void decrementLives(int amount) {
        int livesLost = Math.min(amount, lives);
        lives -= livesLost;

        Level level = getLevel();
        double lowestPlatformY = -1;
        double leftEdge = 0;
        for (Double y : level.getPlatformEdges().keySet()) {
            if (y > lowestPlatformY) {
                lowestPlatformY = y;
                leftEdge = level.getPlatformLeftEdge(y);
            }
        }
        if (lowestPlatformY < 0) {
            lowestPlatformY = 900.0;
            leftEdge = 100.0;
        }
        getPosition().setX(leftEdge + 10.0);
        getPosition().setY(lowestPlatformY - getHeight() + PLATFORM_OFFSET);

        isJumping = false;
        isFalling = false;
        jumpFrames = 0;
        updateCollisionArea();

        if (lives <= 0) {
            getGameEngine().setState(GameState.DEATH);
        }
    }

    @Override
    public void update(double deltaTime) {
        Position pos = getPosition();
        Level level = getLevel();
        double newX = pos.getX();
        double newY = pos.getY();

        if (moveDirection == Direction.LEFT) {
            newX -= 10.0 * deltaTime * 30;
        } else if (moveDirection == Direction.RIGHT) {
            newX += 10.0 * deltaTime * 30;
        }

        // Movimento em escada
        if (!isJumping && !isFalling) {
            if ((moveDirection == Direction.UP || moveDirection == Direction.DOWN) && isNearOrOnLadder(newX, newY)) {
                double[] range = getLadderRange(newX, newY);
                if (range != null) {
                    if (moveDirection == Direction.UP && newY > range[0]) {
                        newY -= 10.0 * deltaTime * 30;
                    } else if (moveDirection == Direction.DOWN && newY < range[1]) {
                        newY += 10.0 * deltaTime * 30;
                        // Alinhar com a plataforma ao atingir o final da escada
                        double baseY = newY + getHeight() - PLATFORM_OFFSET;
                        double platformY = getPlatformBelow(level, baseY);
                        if (platformY != -1 && baseY >= platformY) {
                            newY = platformY - getHeight() + PLATFORM_OFFSET;
                            // Garantir que n찾o caia ap처s sair da escada
                            isFalling = false;
                        }
                    }
                }
            }
        }

        if (isJumping) {
            jumpFrames++;
            double progress = (double) jumpFrames / JUMP_DURATION;
            if (progress <= 1.0) {
                newY = jumpY - JUMP_HEIGHT * (4 * progress - 4 * progress * progress);

                for (Double platformY : level.getPlatformEdges().keySet()) {
                    if (newY + getHeight() - PLATFORM_OFFSET > platformY && Math.abs(platformY - (newY + getHeight() - PLATFORM_OFFSET)) < 5 && platformY != jumpY + getHeight() - PLATFORM_OFFSET) {
                        double left = level.getPlatformLeftEdge(platformY);
                        double right = level.getPlatformRightEdge(platformY);
                        if (newX >= left && newX <= right) {
                            newY = platformY - getHeight() + PLATFORM_OFFSET;
                            isJumping = false;
                            jumpFrames = 0;
                            break;
                        }
                    }
                }
            } else {
                isJumping = false;
                jumpFrames = 0;
                newY = jumpY;
                if (!isOnPlatform(newX, newY) && !level.isNearLadder(newX, newY)) {
                    isFalling = true;
                    fallStartX = newX;
                }
            }
        }

        if (!isJumping && !isFalling && !level.isNearLadder(newX, newY) && !isOnPlatform(newX, newY)) {
            isFalling = true;
            fallStartX = newX;
        }

        if (isFalling) {
            newY += FALL_SPEED * deltaTime;
            if (isOnPlatform(newX, newY)) {
                double closestPlatformY = 900.0;
                double minDelta = Double.MAX_VALUE;
                for (Double platformY : level.getPlatformEdges().keySet()) {
                    if (platformY >= newY + getHeight() - PLATFORM_OFFSET - 10 && platformY <= newY + getHeight() - PLATFORM_OFFSET + 10) {
                        double left = level.getPlatformLeftEdge(platformY);
                        double right = level.getPlatformRightEdge(platformY);
                        if (newX >= left && newX <= right) {
                            double delta = Math.abs(platformY - (newY + getHeight() - PLATFORM_OFFSET));
                            if (delta < minDelta) {
                                minDelta = delta;
                                closestPlatformY = platformY;
                            }
                        }
                    }
                }
                newY = closestPlatformY - getHeight() + PLATFORM_OFFSET;
                isFalling = false;
            } else if (level.isNearLadder(newX, newY)) {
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
            } else if (newY + getHeight() - PLATFORM_OFFSET >= 900.0) {
                newY = 900.0 - getHeight() + PLATFORM_OFFSET;
                isFalling = false;
            }
        }

        newX = Math.max(0, Math.min(newX, level.getScreenWidth() - getWidth()));
        newY = Math.max(0.0 - getHeight() + PLATFORM_OFFSET, Math.min(newY, level.getScreenHeight() - getHeight()));

        pos.setX(newX);
        pos.setY(newY);
        updateCollisionArea();
        checkCollisions();
    }

    private boolean isOnPlatform(double x, double y) {
        for (Double platformY : getLevel().getPlatformEdges().keySet()) {
            // Aumentar a toler창ncia para 15 unidades
            if (Math.abs(platformY - (y + getHeight() - PLATFORM_OFFSET)) < 15) {
                double left = getLevel().getPlatformLeftEdge(platformY);
                double right = getLevel().getPlatformRightEdge(platformY);
                if (x >= left && x <= right) return true;
            }
        }
        return false;
    }

    private boolean isNearOrOnLadder(double x, double y) {
        for (Level.Ladder ladder : getLevel().getLaddersRange()) {
            double yTop = Math.min(ladder.yStart, ladder.yEnd);
            double yBottom = Math.max(ladder.yStart, ladder.yEnd);
            boolean nearX = Math.abs(ladder.x - x) < 10;
            boolean betweenY = y + getHeight() > yTop - 50 && y < yBottom + 50;
            if (nearX && betweenY) {
                return true;
            }
        }
        return false;
    }

    private double[] getLadderRange(double x, double y) {
        for (Level.Ladder ladder : getLevel().getLaddersRange()) {
            double yTop = Math.min(ladder.yStart, ladder.yEnd);
            double yBottom = Math.max(ladder.yStart, ladder.yEnd);
            boolean nearX = Math.abs(ladder.x - x) < 10;
            boolean betweenY = y + getHeight() > yTop - 50 && y < yBottom + 50;
            if (nearX && betweenY) {
                return new double[]{yTop, yBottom};
            }
        }
        return null;
    }

    private void checkCollisions() {
        for (GameObject obj : getGameEngine().getGameObjects()) {
            if (obj == this) continue;
            if (!this.getCollisionArea().intersects(obj.getCollisionArea())) continue;

            if (obj instanceof Collectible) {
                ((Collectible) obj).collect(this);
            } else if (obj instanceof Feather) {
                decrementLives(1);
            } else if (obj instanceof Opponent opponent && opponent.getType() != OpponentType.FEATHER_MACHINE && opponent.getType() != OpponentType.GIANT_ROOSTER) {
                decrementLives(1);
            } else if (obj instanceof Opponent opponent && opponent.getType() == OpponentType.GIANT_ROOSTER) {
                decrementLives(2);
            }
        }
    }

    /**
     * Obt챕m a coordenada Y da plataforma imediatamente abaixo da posi챌찾o fornecida.
     *
     * @param level N챠vel atual
     * @param baseY Posi챌찾o Y da base do jogador (position.getY() + height - PLATFORM_OFFSET)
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