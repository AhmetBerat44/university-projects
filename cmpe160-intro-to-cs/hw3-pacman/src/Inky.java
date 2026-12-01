import java.util.ArrayList;
import java.util.Random;


//Inky->chase pac-man randomly(cyan ghost).
//Chase pac-man in %60 probability while move randomly in %40 probability.
public class Inky extends Enemy {

    private static final double CHASE_PROBABILITY = 0.60;

    // Direction deltas for neighbour scan (order does not affect targeting here)
    private static final int[] D_ROW = {-1, 1, 0, 0};
    private static final int[] D_COL = { 0, 0,-1, 1};

    private final Random random;
    //First position
    public Inky(Position position) {
        super(position);
        this.random = new Random();
    }
    //First position and direction algorithm
    public Inky(Position pos, BFSPathFinder finder) {
        super(pos, finder);
        this.random = new Random();
    }

    //logic of determining the move direction
    @Override
    public Position abc(Player player, MapData mapData) {
        //%60 is checked
        if (random.nextDouble() < CHASE_PROBABILITY) {
            // Direct chase to pac-man
            return player.getPos();
        }
        //%40 is checked.
        // move in walkable neighbours
        ArrayList<Position> neighbours = new ArrayList<>();
        //checking the 4 ways
        for (int i = 0; i < 4; i++) {
            int nr = pos.getRow() + D_ROW[i];
            int nc = pos.getCol() + D_COL[i];
            //if new coordinate is suitable to go,add to list.
            if (mapData.isValidMove(nr, nc)) {
                neighbours.add(new Position(nr, nc));
            }
        }

        // Pick one at random; fall back to player if no neighbour available.
        if (neighbours.isEmpty()) {
            return player.getPos();
        }
        return neighbours.get(random.nextInt(neighbours.size()));
    }
}