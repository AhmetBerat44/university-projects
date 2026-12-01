// Ahmet Berat Ozdemir
// 2024400015

import java.io.*;              // in order to read the file
import java.util.ArrayList;   // for Dynamic listing

public class Main {
    public static void main(String[] args) throws Exception {

        // Canvas size
        final int width  = 800;
        final int height = 800;

        // window settings such as title,widht,heigth and "StdDraw.enableDoubleBuffering();  " to prevent flicker
        StdDraw.setCanvasSize(width, height);
        StdDraw.setXscale(0, width);
        StdDraw.setYscale(0, height);
        StdDraw.setTitle("Super Mario Bros.");
        StdDraw.enableDoubleBuffering();

        // Level hints (shown in HUD)
        String clue_no0 = "Go to the exit Kingo!";
        String clue_no1 = "Do not collide with mushrooms!";
        String clue_no2 = "coins must be collected!";
        String clue_no3 = "Dodge the enemy bullets and reach the exit Boss!";

        // reading Map datas from the file
        int[][] obstacles = loadFile("data/obstacles.txt"); // blocks
        int[][] pipes     = loadFile("data/pipes.txt");     // pipes
        int[][] portals   = loadFile("data/portals.txt");   // portals

        String coinPath = "data/coins.txt";
        int[][] coins = loadFile(coinPath); // coins

        // Creating yhe map object
        Map map = new Map(obstacles, pipes, portals);
        map.setCoins(coins); // adding coins


        // Level 1 → no enemy no coin just run
        ArrayList<Enemy> enemies1 = new ArrayList<>();
        Level level1 = new Level(1, enemies1, clue_no0, new int[0][0]);

        // Level 2 → normal enemies
        ArrayList<Enemy> enemies2 = new ArrayList<>();
        enemies2.add(new Enemy(340, 580, 40, 0, 260, 420)); // patrol enemy
        enemies2.add(new Enemy(440, 300, 40, 1, 380, 500));
        Level level2 = new Level(2, enemies2, clue_no1, new int[0][0]);

        // Level 3 → coin raid
        ArrayList<Enemy> enemies3 = new ArrayList<>();
        enemies3.add(new Enemy(340, 580, 40, 0, 260, 420));
        enemies3.add(new Enemy(440, 300, 40, 1, 380, 500));
        Level level3 = new Level(3, enemies3, clue_no2, coins);

        // Level 4 → fighting enemies
        ArrayList<Enemy> enemies4 = new ArrayList<>();

        // Shooting enemy with boolean parameters
        enemies4.add(new Enemy(300, 580, 50, 0, 265, 415, true));
        enemies4.add(new Enemy(390, 300, 50, 0, 280, 470, true));

        Level level4 = new Level(4, enemies4, clue_no3, new int[0][0]);

        // Level list
        ArrayList<Level> levelList = new ArrayList<>();
        levelList.add(level1);
        levelList.add(level2);
        levelList.add(level3);
        levelList.add(level4);

        Game game = new Game(levelList, map);
        game.run(); // Main game loop
    }

    //function to read data from the file
    private static int[][] loadFile(String filename) throws IOException {

        ArrayList<int[]> rows = new ArrayList<>();

        File file = new File(filename);

        // if there is no data , give warning
        if (!file.exists()) {
            System.out.println("warning: " + filename + " could not been found!");
            return new int[0][0];
        }

        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;

        // read line by line
        while ((line = br.readLine()) != null) {

            // {} clear with trim method
            line = line.replace("{", "").replace("}", "").trim();

            if (line.isEmpty()) continue;

            // split according to ","
            String[] parts = line.split("[,\\s]+");

            ArrayList<Integer> numbers = new ArrayList<>();

            // string → int transformation
            for (String part : parts) {
                if (!part.isEmpty()) {
                    numbers.add(Integer.parseInt(part.trim()));
                }
            }

            // turning line into int array
            if (numbers.size() > 0) {
                int[] row = new int[numbers.size()];
                for (int i = 0; i < numbers.size(); i++) {
                    row[i] = numbers.get(i);
                }
                rows.add(row);
            }
        }

        br.close();

        // ArrayList → 2D array transformation
        return rows.toArray(new int[0][0]);
    }
}