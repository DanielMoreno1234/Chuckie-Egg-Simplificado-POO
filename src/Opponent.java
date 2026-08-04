import java.util.Objects;

class Opponent extends GameObject {
    private OpponentType type;
    private double speed;
    private IBehaviour behaviour;
    private Direction direction;

    public Opponent(double x, double y, OpponentType type, double speed,
                    IBehaviour behaviour, GameEngine gameEngine, Level level) {
        super(x, y, 35, 50, gameEngine, level);
        this.type = Objects.requireNonNull(type);
        this.behaviour = Objects.requireNonNull(behaviour);
        if (speed < 0) throw new IllegalArgumentException("Speed must be non-negative");
        this.speed = speed;
        this.direction = Direction.RIGHT; // Direção inicial por defeito
    }

    public OpponentType getType() {
        return type;
    }

    public double getSpeed() {
        return speed;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    @Override
    public void update(double deltaTime) {
        double previousX = getPosition().getX();
        behaviour.updateOpponent(this, deltaTime);
        double currentX = getPosition().getX();
        updateCollisionArea();

        if (currentX > previousX) {
            direction = Direction.RIGHT;
        } else if (currentX < previousX) {
            direction = Direction.LEFT;
        }

        boolean playerHit = false;

        if (type == OpponentType.GIANT_ROOSTER)  {
            double step = (currentX > previousX) ? 1.0 : -950.0;

            for (double x = previousX; step > 0 ? x <= currentX : x >= currentX; x += step) {
                getPosition().setX(x);
                updateCollisionArea();
                collectNearbyCorns();

                if (!playerHit && checkPlayerCollision()) {
                    playerHit = true;
                }
            }
        } else {
            checkPlayerCollision();
        }
    }

    private void collectNearbyCorns() {
        for (GameObject obj : getGameEngine().getGameObjects()) {
            if (obj instanceof Corn corn && !corn.isCollected()) {
                if (this.getCollisionArea().intersects(corn.getCollisionArea())) {
                    corn.collect(this);
                    System.out.println("Giant Rooster ate a corn at: (" + corn.getPosition().getX() + ", " + corn.getPosition().getY() + ")");
                }
            }
        }
    }

    /**
     * Retorna o comportamento atual do oponente.
     * @return instância de IBehaviour associada a este oponente
     */
    public IBehaviour getBehaviour() {
        return behaviour;
    }


    private boolean checkPlayerCollision() {
        Player player = getGameEngine().getPlayer();
        if (this.getCollisionArea().intersects(player.getCollisionArea())) {
            if (type == OpponentType.GIANT_ROOSTER) {
                player.decrementLives(2);
            } else if (type != OpponentType.FEATHER_MACHINE) {
                player.decrementLives(1);
            }
            return true;
        }
        return false;
    }
}
