// Ahmet Berat Ozdemir
// 2024400015

import java.awt.*;
import java.util.ArrayList;

public class Game {

    // Game Data
    private ArrayList<Level> levels; // Listing of all game levels
    private Map map;                  // Game map object
    private int width;                // Game window width
    private int height;               // Game window height
    private boolean followCamera = false; // Toggle for camera follow mode

    private int pauseDuration = 16; // Delay between frames

    // Game Colors
    private static final Color SKY      = new Color(146, 144, 255); // Sky background
    private static final Color BROWN    = new Color(153, 78, 0);    // Standard block color
    private static final Color D_BROWN  = new Color(100, 50, 0);    // Darker block for outlines
    private static final Color GOLD     = new Color(255, 183, 0);   // Gold color for highlights
    private static final Color WHITE    = Color.WHITE;              // White color for text
    private static final Color HUD_COLOR = new Color(20, 20, 60);  // HUD background color

    //Constructor
    public Game(ArrayList<Level> levels, Map map) {
        this.levels = levels;
        this.map    = map;
        this.width  = 800;
        this.height = 800;
    }

    //Main Game Loop
    public void run() throws InterruptedException {
        Mario mario = new Mario(60, 720); // Initializing player character
        startScreen(mario);               // Showing start screen

        long gameStartTime = System.currentTimeMillis(); // Tracking total playtime
        int currentLevelIndex = 0;                     // Start from first level
        boolean restart = false;                        // Flag to restart game

// Loop through all levels
        while (currentLevelIndex < levels.size()) {
            Level currentLevel = levels.get(currentLevelIndex);

            // Initialize enemies only once when the level starts
            ArrayList<Enemy> currentEnemies = new ArrayList<>();
            for (Enemy e : currentLevel.getEnemies()) {
                if (e.isShooting()) {
                    currentEnemies.add(new Enemy(e.getX(), e.getY(), e.getSize(), 0,
                            e.getX1(), e.getX2(), true));
                } else {
                    currentEnemies.add(new Enemy(e.getX(), e.getY(), e.getSize(), 0,
                            e.getX1(), e.getX2()));
                }
            }

            // Set coins for the current level. We don't want to reset them if Mario dies.
            map.setCoins(currentLevel.getCoins());
            ArrayList<Integer> activeCoinIndices = new ArrayList<>();
            for (int i = 0; i < map.getAllCoins().length; i++) {
                activeCoinIndices.add(i);
            }

            boolean levelComplete = false;
            restart = false;

            // OUTER LOOP: If Mario dies, he respawns here, but the map state stays the same
            while (!levelComplete && !restart) {
                mario.respawn();   // Reset Mario's position for this new life
                int frame = 0;

                // INNER LOOP: Runs every frame while Mario is alive
                while (!levelComplete && !restart && !mario.hasFellOffScreen()) {

                    // Toggle camera mode with 'C'
                    if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_C)) {
                        followCamera = !followCamera;
                        Thread.sleep(200); // Small delay to prevent double-press
                    }

                    // Full game reset with 'R'
                    if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_R)) {
                        mario.respawn();
                        currentLevelIndex = 0;
                        gameStartTime = System.currentTimeMillis();
                        restart = true;
                        break;
                    }

                    // Apply physics and check ground collision
                    applyGravity(mario);
                    boolean wasGrounded = map.isOnGround(mario.x, mario.y, mario.getSize() / 2.0,
                            mario.speedY, width, height);

                    int sResult = mario.handleInput(frame, wasGrounded);

                    if (!mario.isDeathAnimating()) {
                        int oldY = mario.y;
                        boolean isGroundedNow = map.isOnGround(mario.x, oldY, mario.getSize() / 2.0,
                                mario.speedY, width, height);

                        mario.y += (int) mario.speedY;

                        // Snap to surface if falling and hitting the ground
                        if (isGroundedNow && mario.speedY <= 0) {
                            mario.y = map.snapToSurface(mario.x, oldY, mario.getSize() / 2.0);
                            mario.speedY = 0;
                        }

                        // Bounce off ceiling
                        if (map.isOnCeiling(mario.x, oldY, mario.getSize() / 2.0,
                                mario.speedY, width, height)) {
                            mario.speedY = -1;
                        }

                        // Resolve wall collisions
                        int newX = map.resolveHorizontalCollision(mario.x, mario.y, mario.getSize() / 2.0);
                        if (newX != mario.x) mario.syncX(newX);

                        // Die if falling off the map
                        if (mario.y < -60 && !mario.isDead()) mario.die();
                    }

                    // Check if Mario entered a portal/pipe (sResult == 1 means S key was pressed)
                    if (!mario.isDead() && !mario.isDeathAnimating()) {
                        map.handleTeleport(mario, sResult == 1);
                    }

                    // Check enemy and projectile collisions
                    if (!mario.isDead() && !mario.isDeathAnimating()) {
                        for (Enemy e : currentEnemies) {
                            if (mario.checkEnemyCollision(e)) { mario.die(); break; }

                            if (e.isShooting()) {
                                if (e.checkProjectileHit(mario.x, mario.y, mario.getSize() / 2)) {
                                    mario.die(); break;
                                }
                            }
                        }
                    }

                    map.collectCoin(mario);

                    // Update enemy positions and logic
                    for (Enemy e : currentEnemies) {
                        if (e.isShooting()) e.moveWithShooting(mario.x, mario.y);
                        else e.move();
                    }

                    // Check win condition (Level 3 requires collecting all coins)
                    if (!mario.isDead() && !mario.isDeathAnimating() && map.isAtExit(mario)) {
                        boolean canFinish = (currentLevel.getId() != 3) ||
                                map.allCoinsCollected(activeCoinIndices);
                        if (canFinish) levelComplete = true;
                    }

                    // Render everything to the screen
                    String elapsed = getTime(gameStartTime);
                    drawAll(mario, currentEnemies, currentLevel, elapsed,
                            mario.getDeathCount(), activeCoinIndices);

                    StdDraw.show();
                    Thread.sleep(pauseDuration);
                    frame++;
                }
                // Inner loop is done. If it's not a restart and the level hasn't finished,
                // Mario is dead and the outer loop continues (respawning Mario).
            }
            // Skipping to next iteration if restarting
            if (restart) continue;

            // Showing level complete banner
            if (levelComplete) {
                String elapsed = getTime(gameStartTime);
                levelBanner(currentLevelIndex + 1, currentLevel, currentEnemies, mario, elapsed);
                currentLevelIndex++;
            }
        }

        //End Game Screen
        if (!restart) {
            String finalTime = getTime(gameStartTime);
            int choice = endScreen(finalTime, mario.getDeathCount());
            if (choice == 1) {
                run(); // Restart the game
            } else {
                System.exit(0); // Exit
            }
        }
    }

    //Gravity Effect
    private void applyGravity(Mario mario) {
        if (!mario.isDeathAnimating()) {
            mario.speedY -= mario.gravity; // Apply downward acceleration
            if (mario.speedY < -18) mario.speedY = -18; // Terminal velocity
        }
    }

    //Drawing Game Objects
    private void drawAll(Mario mario, ArrayList<Enemy> enemies, Level level,
                         String elapsed, int deaths, ArrayList<Integer> activeCoinIndices) {
        // Adjust camera if follow mode is active
        if (followCamera) {
            double cx = Math.max(200, Math.min(600, mario.x));
            double cy = Math.max(200, Math.min(600, mario.y));
            StdDraw.setXscale(cx - 200, cx + 200);
            StdDraw.setYscale(cy - 200, cy + 200);
        } else {
            StdDraw.setXscale(0, 800);
            StdDraw.setYscale(0, 800);
        }

        StdDraw.clear(SKY);
        mario.draw();
        map.draw(activeCoinIndices);
        for (Enemy e : enemies) e.draw();

        // Drawing HUD overlay
        StdDraw.setXscale(0, 800);
        StdDraw.setYscale(0, 800);
        drawHUD(level, elapsed, deaths);
    }

    //Heads-Up Display
    private void drawHUD(Level level, String elapsed, int deaths) {
        StdDraw.setPenColor(HUD_COLOR);
        StdDraw.filledRectangle(400, 55, 400, 55);
        StdDraw.setPenColor(new Color(60, 60, 120));
        StdDraw.rectangle(400, 55, 400, 55);

        // Player instructions
        StdDraw.setPenColor(WHITE);
        StdDraw.setFont(new Font("Monospaced", Font.BOLD, 13));
        StdDraw.textLeft(10, 92, "Move: [A] [D] [W]");
        StdDraw.textLeft(10, 73, "Restart: [R]");
        StdDraw.textLeft(10, 54, "Camera: [C]");

        // Level clue
        StdDraw.setPenColor(new Color(255, 80, 80));
        StdDraw.text(400, 73, level.getClue());

        // Level info
        StdDraw.setPenColor(WHITE);
        StdDraw.textRight(790, 92, "Level " + level.getId());
        StdDraw.textRight(790, 73, elapsed);
        StdDraw.setPenColor(new Color(255, 100, 100));
        StdDraw.textRight(790, 54, "Deaths: " + deaths);
    }

    //Start Screen Animation
    public void startScreen(Mario mario) throws InterruptedException {
        mario.respawn();
        mario.y = 180;
        mario.syncX(400);

        while (true) {
            StdDraw.clear(SKY);

            // Drawing background blocks
            for (int gx = 20; gx <= 780; gx += 40)
                for (int gy = 20; gy <= 140; gy += 40)
                    StdDraw.picture(gx, gy, "assets/block.png", 40, 40);

            // Drawing game title
            StdDraw.setPenColor(BROWN);
            StdDraw.filledRectangle(400, 585, 210, 85);
            StdDraw.setPenColor(D_BROWN);
            StdDraw.rectangle(400, 585, 210, 85);
            StdDraw.setPenColor(GOLD);
            StdDraw.setFont(new Font("Monospaced", Font.BOLD, 38));
            StdDraw.text(400, 620, "SUPER");
            StdDraw.setFont(new Font("Monospaced", Font.BOLD, 46));
            StdDraw.text(400, 562, "MARIO BROS.");

            // Displaying instructions
            StdDraw.setPenColor(WHITE);
            StdDraw.setFont(new Font("Monospaced", Font.BOLD, 16));
            StdDraw.text(400, 490, "Press [Space] to start");
            StdDraw.setFont(new Font("Monospaced", Font.BOLD, 13));
            StdDraw.text(400, 465, "Move: [A] [D] [W]");
            int fps = 1000 / Math.max(1, pauseDuration);
            StdDraw.text(400, 443, "FPS: ~" + fps + "   Adjust: [←] [→]");

            // Handling player input & gravity
            applyGravity(mario);
            boolean wasGrounded = (mario.y - mario.getSize() / 2.0 <= 160) && mario.speedY <= 0;
            mario.handleInput(0, wasGrounded);

            if (wasGrounded && mario.speedY <= 0) {
                mario.y = 176;
                mario.speedY = 0;
            } else {
                mario.y += (int) mario.speedY;
                if (mario.y - mario.getSize() / 2.0 <= 160 && mario.speedY <= 0) {
                    mario.y = 176;
                    mario.speedY = 0;
                }
            }

            // Keeping Mario inside screen
            if (mario.x < 20)  mario.syncX(20);
            if (mario.x > 780) mario.syncX(780);

            mario.draw();

            // Adjusting FPS
            if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_LEFT)) {
                pauseDuration = Math.min(100, pauseDuration + 1);
                try { Thread.sleep(60); } catch (Exception e) {}
            }
            if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_RIGHT)) {
                pauseDuration = Math.max(5, pauseDuration - 1);
                try { Thread.sleep(60); } catch (Exception e) {}
            }
            if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_SPACE)) break;

            StdDraw.show();
            Thread.sleep(pauseDuration);
        }
    }

    //Level Complete Banner
    public long levelBanner(int id, Level currentLevel, ArrayList<Enemy> currentEnemies,
                            Mario mario, String elapsedTime) throws InterruptedException {
        long start = System.currentTimeMillis();
        while (true) {
            StdDraw.clear(SKY);
            map.draw(new ArrayList<>());
            for (Enemy e : currentEnemies) e.draw();
            mario.draw();

            StdDraw.setPenColor(new Color(15,15,70));
            StdDraw.filledRectangle(400, 420, 400, 100);
            StdDraw.setPenColor(GOLD);
            StdDraw.rectangle(400, 420, 400, 80);
            StdDraw.setFont(new Font("Monospaced", Font.BOLD, 28));
            StdDraw.text(400, 440, "Level " + id + " Complete!");
            StdDraw.setPenColor(WHITE);
            StdDraw.setFont(new Font("Monospaced", Font.BOLD, 15));
            StdDraw.text(400, 408, "Press [Space] to Continue");

            drawHUD(currentLevel, elapsedTime, mario.getDeathCount());
            StdDraw.show();
            if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_SPACE)) break;
            Thread.sleep(25);
        }
        return System.currentTimeMillis() - start;
    }

    //End Game Screen
    public int endScreen(String elapsedTime, int deathCount) throws InterruptedException {
        int selected = 1;
        while (true) {
            StdDraw.clear(new Color(15, 15, 70));

            StdDraw.setPenColor(GOLD);
            StdDraw.setFont(new Font("Monospaced", Font.BOLD, 64));
            StdDraw.text(400, 610, "You Won!");

            String[] options = {"Exit", "Restart"};
            int[] optionY    = {500, 450};
            for (int i = 0; i < options.length; i++) {
                if (i == selected) {
                    StdDraw.setPenColor(GOLD);
                    StdDraw.setFont(new Font("Monospaced", Font.BOLD, 24));
                    StdDraw.text(400, optionY[i], "> " + options[i] + " <");
                } else {
                    StdDraw.setPenColor(new Color(180, 180, 220));
                    StdDraw.setFont(new Font("Monospaced", Font.PLAIN, 22));
                    StdDraw.text(400, optionY[i], options[i]);
                }
            }

            // Showing stats
            StdDraw.setPenColor(WHITE);
            StdDraw.setFont(new Font("Monospaced", Font.BOLD, 16));
            StdDraw.text(400, 380, "Time: " + elapsedTime);
            StdDraw.text(400, 355, "Deaths: " + deathCount);

            StdDraw.show();
            Thread.sleep(50);

            // Navigating the menu
            if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_UP)) {
                selected = (selected + 1) % 2;
                Thread.sleep(200);
            }
            if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_DOWN)) {
                selected = (selected + 1) % 2;
                Thread.sleep(200);
            }
            if (StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_SPACE)) return selected;
        }
    }

    //Getting Formatted Time
    public String getTime(long startingTime) {
        long elapsed = System.currentTimeMillis() - startingTime;
        long ms   = (elapsed % 1000) / 10;
        long secs = (elapsed / 1000) % 60;
        long mins = (elapsed / 60000) % 60;
        return String.format("%02d:%02d:%02d", mins, secs, ms);
    }
}