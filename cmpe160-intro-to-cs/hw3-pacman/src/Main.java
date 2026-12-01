import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

    //Target frame duration
    private static final long FRAME_MS = 16;

     static void main(String[] args) {
        try {

            //Loading the map and build immutable MapData

            MapData mapData = loadingMapData("data/map.txt");


            // Creating game entities
            Player player = new Player(mapData.getPlayerStart());

            // One shared BFSPathFinder instance is reused by all ghosts
            BFSPathFinder finder = new BFSPathFinder();

            Enemy[] enemies = new Enemy[] {
                    new Pinky(mapData.getPinkyStart(),  finder),
                    new Inky(mapData.getInkyStart(),   finder),
                    new Blinky(mapData.getBlinkyStart(), finder)
            };

            // 3.Initialising the game and renderer

            Game game     = new Game(player, enemies, mapData);
            GameRenderer renderer = new GameRenderer(mapData, game);
            renderer.setupDraw();

            //Game loop
            while (true) {
                long frameStart = System.currentTimeMillis();

                game.handleInput();   // keyboard → state transitions & buffered input
                game.update();        // simulation step
                renderer.tickAnimation(); //animation counter
                renderer.drawGame();  // rendering everything

                // Sleep for the remainder of the 16 ms budget
                long elapsed = System.currentTimeMillis() - frameStart;
                long sleep   = FRAME_MS - elapsed;
                if (sleep > 0) {
                    try {
                        Thread.sleep(sleep);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }

        } catch (FileNotFoundException e) {
            //catching the unpredictable failure
            System.out.println("Map file could not be loaded.");
            e.printStackTrace();
        }
    }


    // Map loading (unchanged from the provided skeleton)

    private static MapData loadingMapData(String filePath) throws FileNotFoundException {
        Scanner scanner = new Scanner(new File(filePath));
        // Reading grid dimensions
        int rows = scanner.nextInt();
        int cols = scanner.nextInt();
        scanner.nextLine();
        // Parsing Player starting coordinates
        String[] playerLine = scanner.nextLine().split(" ");
        Position playerStart = new Position(
                Integer.parseInt(playerLine[1]),
                Integer.parseInt(playerLine[2])
        );
        // Parsing starting positions for different ghost types
        String[] directEnemyLine = scanner.nextLine().split(" ");
        Position directEnemyStart = new Position(
                Integer.parseInt(directEnemyLine[1]),
                Integer.parseInt(directEnemyLine[2])
        );

        String[] randomChaseEnemyLine = scanner.nextLine().split(" ");
        Position randomChaseEnemyStart = new Position(
                Integer.parseInt(randomChaseEnemyLine[1]),
                Integer.parseInt(randomChaseEnemyLine[2])
        );

        String[] closestCornerEnemyLine = scanner.nextLine().split(" ");
        Position closestCornerEnemyStart = new Position(
                Integer.parseInt(closestCornerEnemyLine[1]),
                Integer.parseInt(closestCornerEnemyLine[2])
        );
        //Parsing corner definitions used for ghost patrol/scatter logic
        String[] cornerHeader = scanner.nextLine().split(" ");
        int cornerCount = Integer.parseInt(cornerHeader[1]);

        Position[] corners = new Position[cornerCount];
        for (int i = 0; i < cornerCount; i++) {
            int r = scanner.nextInt();
            int c = scanner.nextInt();
            scanner.nextLine();
            corners[i] = new Position(r, c);
        }
        // Parsing visual objects that representing walls and empty spaces
        char[][] map = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            String line = scanner.nextLine();
            for (int j = 0; j < cols; j++) {
                map[i][j] = line.charAt(j);
            }
        }

        scanner.close();
        // Returning an main object containing all parsed information
        return new MapData(
                map,
                playerStart,
                directEnemyStart,
                randomChaseEnemyStart,
                closestCornerEnemyStart,
                corners
        );
    }
