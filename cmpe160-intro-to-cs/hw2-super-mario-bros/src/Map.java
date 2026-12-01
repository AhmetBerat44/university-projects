// Ahmet Berat Ozdemir
// 2024400015

import java.awt.*;              // for Color class (used in drawing pipes and portals)
import java.util.ArrayList;    // for dynamic listing

public class Map {

    private int[][] obstacles;     // obstacles
    private int[][] pipes;         // pipes
    private int[][] portals;       // portals
    private int[][] allCoins;      // all coin positions and sizes
    private boolean[] coinCollected; // tracks whether each coin is collected

    // Constructor(initializes map elements)
    public Map(int[][] obstacles, int[][] pipes, int[][] portals) {
        this.obstacles = obstacles;
        this.pipes = pipes;
        this.portals = portals;
        this.allCoins = new int[0][0]; // initially no coins
        this.coinCollected = new boolean[0]; // no coin collected yet
    }

    // sets coin positions and resets collection status
    public void setCoins(int[][] coins) {
        this.allCoins = coins;
        this.coinCollected = new boolean[coins.length]; // initialize all as uncollected
    }

    // getter for coin collection status
    public boolean[] getCoinCollected() { return coinCollected; }

    // getter for all coin data
    public int[][] getAllCoins() { return allCoins; }

    // drawing all map elements
    public void draw(ArrayList<Integer> activeCoinIndices) {

        // drawing obstacle blocks using image
        for (int[] obs : obstacles) {
            StdDraw.picture(obs[0], obs[1], "assets/block.png",
                    obs[2] * 2, obs[3] * 2); // width and height are doubled (half-size system)
        }

        // drawing pipes (filled + border)
        StdDraw.setPenColor(new Color(255, 200, 0)); // fill color
        for (int[] pipe : pipes)
            StdDraw.filledRectangle(pipe[0], pipe[1], pipe[2], pipe[3]);

        StdDraw.setPenColor(new Color(200, 140, 0)); // border color
        for (int[] pipe : pipes)
            StdDraw.rectangle(pipe[0], pipe[1], pipe[2], pipe[3]);

        // drawing portals (filled + border)
        StdDraw.setPenColor(new Color(200, 0, 0));
        for (int[] portal : portals)
            StdDraw.filledRectangle(portal[0], portal[1], portal[2], portal[3]);

        StdDraw.setPenColor(new Color(255, 60, 60));
        for (int[] portal : portals)
            StdDraw.rectangle(portal[0], portal[1], portal[2], portal[3]);

        // draw only active and not collected coins
        if (activeCoinIndices != null && !activeCoinIndices.isEmpty()) {
            for (int i : activeCoinIndices) {
                if (i < allCoins.length && !coinCollected[i]) {
                    StdDraw.picture(allCoins[i][0], allCoins[i][1],
                            "assets/coin.png",
                            allCoins[i][2] * 2, allCoins[i][3] * 2);
                }
            }
        }
    }

    // checks if Mario is on any surfaace
    public boolean isOnGround(int x, int y, double halfSize, double speedY, int worldW, int worldH) {

        if (speedY > 0) return false; // if mario moving up, he cannot be on ground

        double feetY = y - halfSize;            // current bottom position
        double nextFeetY = feetY + speedY;      // next frame bottom position

        if (nextFeetY <= 1) return true;

        // checking all rectangles (obstacles, pipes, portals)
        int[][][] allRects = {obstacles, pipes, portals};

        for (int[][] rects : allRects) {
            if (rects == null) continue;

            for (int[] r : rects) {
                double top = r[1] + r[3];
                double left = r[0] - r[2];
                double right = r[0] + r[2];

                // horizontal check
                if (x + halfSize - 4 > left && x - halfSize + 4 < right) {

                    // checking if Mario is landing on top surface
                    if (feetY >= top - 0.1 && nextFeetY <= top + 0.1)
                        return true;
                }
            }
        }
        return false;
    }

    // checking if Mario hits ceiling while jumping
    public boolean isOnCeiling(int x, int y, double halfSize, double speedY, int worldW, int worldH) {

        if (speedY <= 0) return false;

        double headY = y + halfSize;               // current head position
        double nextHeadY = headY + speedY + 1;     // next head position

        for (int[] obs : obstacles) {
            double bottom = obs[1] - obs[3];
            double left = obs[0] - obs[2];
            double right = obs[0] + obs[2];

            if (x + halfSize - 4 > left && x - halfSize + 4 < right)
                if (headY <= bottom + 1 && nextHeadY >= bottom - 1)
                    return true; // collision with ceiling
        }
        return false;
    }

    // resolves horizontal collision (prevents Mario from passing through walls)
    public int resolveHorizontalCollision(int x, int y, double halfSize) {

        int newX = x; // start with current x

        // check collision with obstacles and portals
        int[][][] allRects = {obstacles, portals};

        for (int[][] rects : allRects) {
            if (rects == null) continue;

            for (int[] r : rects) {
                double left = r[0] - r[2];
                double right = r[0] + r[2];
                double bottom = r[1] - r[3];
                double top = r[1] + r[3];

                // collision check
                if (newX + halfSize > left && newX - halfSize < right &&
                        y + halfSize - 4 > bottom && y - halfSize + 4 < top) {

                    double overlapLeft = (newX + halfSize) - left;
                    double overlapRight = right - (newX - halfSize);

                    // push Mario to nearest side
                    if (overlapLeft < overlapRight)
                        newX = (int)(left - halfSize);
                    else
                        newX = (int)(right + halfSize);
                }
            }
        }

        //  handling for pipes
        if (pipes != null) {
            for (int i = 0; i < pipes.length; i++) {

                if (i == 2 || i == 3) continue; // skip exit pipes

                int[] r = pipes[i];

                double left = r[0] - r[2];
                double right = r[0] + r[2];
                double bottom = r[1] - r[3];
                double top = r[1] + r[3];

                // if Mario is very close to top of pipe, do NOT push horizontally
                if (y - halfSize >= top - 10) continue;

                if (newX + halfSize > left && newX - halfSize < right &&
                        y + halfSize - 4 > bottom && y - halfSize + 4 < top) {

                    double overlapLeft = (newX + halfSize) - left;
                    double overlapRight = right - (newX - halfSize);

                    if (overlapLeft < overlapRight)
                        newX = (int)(left - halfSize);
                    else
                        newX = (int)(right + halfSize);
                }
            }
        }

        // keeping Mario inside screen boundaries
        if (newX < halfSize) newX = (int)halfSize;
        if (newX > 800 - halfSize) newX = (int)(800 - halfSize);

        return newX;
    }

    // snaps Mario exactly onto surface after landing
    public int snapToSurface(int x, int oldY, double halfSize) {

        double feetY = oldY - halfSize; // current feet position
        double bestTop = -1; // highest valid surface

        int[][][] allRects = {obstacles, pipes, portals};

        for (int[][] rects : allRects) {
            if (rects == null) continue;

            for (int[] r : rects) {
                double top = r[1] + r[3];
                double left = r[0] - r[2];
                double right = r[0] + r[2];

                if (x + halfSize - 4 > left && x - halfSize + 4 < right) {

                    // choosing highest valid surface under Mario
                    if (feetY >= top - 15 && top > bestTop)
                        bestTop = top;
                }
            }
        }

        if (bestTop >= 0)
            return (int)(bestTop + halfSize);

        return oldY;
    }

    // checks and collects coins
    public int collectCoin(Mario mario) {

        int collected = 0;
        int halfM = mario.getSize() / 2;

        for (int i = 0; i < allCoins.length; i++) {

            if (!coinCollected[i]) {

                // collision check between Mario and coin
                if (Math.abs(mario.x - allCoins[i][0]) < halfM + allCoins[i][2] &&
                        Math.abs(mario.y - allCoins[i][1]) < halfM + allCoins[i][3]) {

                    coinCollected[i] = true; // mark as collected
                    collected++;             // increase counter
                }
            }
        }
        return collected;
    }

    // checking if all required coins are collected
    public boolean allCoinsCollected(ArrayList<Integer> activeCoinIndices) {

        for (int i : activeCoinIndices) {
            if (i < coinCollected.length && !coinCollected[i])
                return false;
        }
        return true;
    }

    // handling teleportation between portals
    public void handleTeleport(Mario mario, boolean sPressed) {

        if (portals == null || portals.length < 4) return;

        int halfM = mario.getSize() / 2;

        int[] upperOpening = portals[1]; // top portal
        int[] lowerOpening = portals[3]; // bottom portal

        // checking if Mario is touching portals
        boolean isTouchingUpper =
                Math.abs(mario.x - upperOpening[0]) <= 18 &&
                        Math.abs(mario.y - upperOpening[1]) <= halfM + upperOpening[3] + 4;

        boolean isTouchingLower =
                Math.abs(mario.x - lowerOpening[0]) <= 18 &&
                        Math.abs(mario.y - lowerOpening[1]) <= halfM + lowerOpening[3] + 4;

        // reseting portal state if not touching
        if (!isTouchingUpper && !isTouchingLower) {
            mario.setInsidePortal(false);
        }

        // teleporting only if mario is not already inside portal
        if (!mario.isInsidePortal()) {

            // upper → lower
            if (isTouchingUpper) {
                mario.x = lowerOpening[0];
                mario.y = lowerOpening[1] + lowerOpening[3] + halfM + 4;
                mario.speedY = 12.0; // push downward
                mario.setInsidePortal(true);
                return;
            }

            // lower → upper
            if (sPressed && isTouchingLower) {
                mario.x = upperOpening[0];
                mario.y = upperOpening[1] - upperOpening[3] - halfM - 4;
                mario.speedY = -2; // slight upward motion
                mario.setInsidePortal(true);
                return;
            }
        }
    }

    // checks if Mario reached exit pipe
    public boolean isAtExit(Mario mario) {

        if (pipes == null || pipes.length < 4) return false;

        for (int i = 2; i < Math.min(4, pipes.length); i++) {

            int[] pipe = pipes[i];

            // Mario must be inside pipe horizontally
            boolean insideX =
                    Math.abs(mario.x - pipe[0]) <= pipe[2] - 8;

            // Mario must be inside vertically
            boolean insideY =
                    Math.abs(mario.y - pipe[1]) <= pipe[3] - 2;

            if (insideX && insideY)
                return true;
        }

        return false;
    }
}