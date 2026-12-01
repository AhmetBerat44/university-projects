import java.awt.event.KeyEvent;
//The core engine of the game.Manages game states, movement logic, collision detection, and score tracking.

public class Game {

    public enum GameState {
        START_SCREEN, // Waiting for user to press Space
        READY,        // 1-second countdown/delay before action starts
        PLAYING,      // Active gameplay simulation
        PAUSED,       // Game logic suspended
        WON,          // All pellets collected
        LOST,         // Player collided with an enemy
    }
    //Enumeration of valid movement directions with their respective row/column deltas.
    public enum Direction {
        UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1), NONE(0, 0);

        private final int dRow;
        private final int dCol;

        Direction(int dRow, int dCol) {
            this.dRow = dRow;
            this.dCol = dCol;
        }

        public int getDRow() { return dRow; }
        public int getDCol() { return dCol; }
    }

    private static final long READY_DURATION_MS = 1000;//Duration of the 'READY' state

    private static final double COLLISION_THRESHOLD = 0.70;//Distance to trigger a game over

    private final Player player;
    private final Enemy[] enemies;
    private       GameState gameState;
    private final MapData mapData;


    private final Position playerStart;
    private final Position[] enemyStarts;


    private long readyStartTime;
    //Game constructor
    public Game(Player player, Enemy[] enemies, MapData mapData) {
        this.player    = player;
        this.enemies   = enemies;
        this.mapData   = mapData;
        this.gameState = GameState.START_SCREEN;
        // Storing initial positions for the restart functionality
        this.playerStart = mapData.getPlayerStart();
        this.enemyStarts = new Position[enemies.length];
        for (int i = 0; i < enemies.length; i++) {
            this.enemyStarts[i] = enemies[i].getPos();
        }
    }
    //Processes keyboard input for both state transitions (Pause, Restart, Quit)and player movement.
    public void handleInput() {
        // Handle discrete key presses
        while (StdDraw.hasNextKeyTyped()) {
            char key = Character.toLowerCase(StdDraw.nextKeyTyped());

            switch (key) {
                case 'q'://Quit game

                    System.exit(0);
                    break;

                case ' '://Start from intor screen
                    if (gameState == GameState.START_SCREEN) {
                        gameState     = GameState.READY;
                        readyStartTime = System.currentTimeMillis();
                    }
                    break;

                case 'p'://Pause the game
                    if (gameState == GameState.PLAYING) {
                        gameState = GameState.PAUSED;
                    } else if (gameState == GameState.PAUSED) {
                        gameState = GameState.PLAYING;
                    }
                    break;

                case 'r'://Restart the game after win/lose
                    if (gameState == GameState.LOST || gameState == GameState.WON) {
                        restartAll();
                    }
                    break;

                default:
                    break;
            }
        }
        // Handling key states for movement (Arrow Keys)
        if (gameState == GameState.PLAYING) {
            if (StdDraw.isKeyPressed(KeyEvent.VK_UP)) {
                player.setRequestedDirection(Direction.UP);
            } else if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN)) {
                player.setRequestedDirection(Direction.DOWN);
            } else if (StdDraw.isKeyPressed(KeyEvent.VK_LEFT)) {
                player.setRequestedDirection(Direction.LEFT);
            } else if (StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)) {
                player.setRequestedDirection(Direction.RIGHT);
            }
        }
    }

    //Updates the game logic for the current frame based on the GameState.
    public void update() {
        switch (gameState) {
            case READY:
                // Wait for the duration to pass before switching to PLAYING
                if (System.currentTimeMillis() - readyStartTime >= READY_DURATION_MS) {
                    gameState = GameState.PLAYING;
                }
                break;

            case PLAYING:
                updatePlayer();      // Move player & handle pellet collection
                updateAllEnemies();  // Update AI pathfinding
                Collision();         // Check for death
                checkWinSituation(); // Check if map is cleared
                break;

            default:

                break;
        }
    }

    public Player    getPlayer()    { return player; }
    public Enemy[]   getEnemies()   { return enemies; }
    public GameState getGameState() { return gameState; }

    //Manages Player movement and grid alignment logic.
    private void updatePlayer() {
        //change position only if alignment is done by player
        if (player.Aligning()) {
            //Try to turn to the "Requested Direction"
            Direction requested = player.getRequestedDirection();
            if (requested != Direction.NONE) {
                int nr = player.getPos().getRow() + requested.getDRow();
                int nc = player.getPos().getCol() + requested.getDCol();
                if (mapData.isValidMove(nr, nc)) {
                    player.setCurrentDirection(requested);
                }
            }
            //Move in the "Current Direction"
            Direction current = player.getCurrentDirection();
            if (current != Direction.NONE) {
                int nr = player.getPos().getRow() + current.getDRow();
                int nc = player.getPos().getCol() + current.getDCol();

                if (mapData.isValidMove(nr, nc)) {
                    player.setPos(new Position(nr, nc));
                    player.setMoving(true);

                    // Pellet collection logic
                    if (mapData.hasPellet(nr, nc)) {
                        mapData.removePellet(nr, nc);
                        player.addScore(10);
                    }
                } else {
                    // Stop movement if hitting a wall
                    player.setMoving(false);
                }
            }
        }
        // Smoothly interpolate visual coordinates
        player.updateposition();
    }
    //Iterates through all enemies to update their positions.
    private void updateAllEnemies() {
        for (Enemy enemy : enemies) {
            //alignment check
            if (enemy.isAligned()) {
                enemy.moveTarget(player, mapData);
            }
            enemy.changePosition();//move
        }
    }
    //Performs distance-based collision detection between the player and ghosts taking their row and column infos and compare with threshold.
    private void Collision() {
        double px = player.getVisualCol();
        double py = player.getVisualRow();

        for (Enemy enemy : enemies) {
            double ex   = enemy.getVisualCol();
            double ey   = enemy.getVisualRow();
            // Euclidean distance formula to check overlap
            double dist = Math.sqrt((px - ex) * (px - ex) + (py - ey) * (py - ey));

            if (dist < COLLISION_THRESHOLD) {
                gameState = GameState.LOST;
                player.setMoving(false);
                return;
            }
        }
    }
    //check the map data if any pellets remain
    private void checkWinSituation() {
        for (int r = 0; r < mapData.getRows(); r++) {
            for (int c = 0; c < mapData.getCols(); c++) {
                if (mapData.hasPellet(r, c)) return;
            }
        }
        gameState = GameState.WON;
    }
    //reseting everything to the first state
    private void restartAll() {
        mapData.resetMap();
        player.resetAll(playerStart);

        for (int i = 0; i < enemies.length; i++) {
            enemies[i].resetPositions(enemyStarts[i]);
        }

        gameState = GameState.START_SCREEN;
    }
}