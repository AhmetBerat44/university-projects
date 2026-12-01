
//Abstract base class for all ghost enemies which means Subclasses implement to provide their individual target strategy.
public abstract class Enemy {

    // enemy speed— slower than Pac-Man
    private static final double VISUAL_SPEED = 0.067;

    // Grid-alignment
    private static final double ALIGN_THRESHOLD = 0.05;

    protected Position pos;
    protected Game.Direction direction;
    protected BFSPathFinder finder;

    protected double visualRow;
    protected double visualCol;
    //enemy constructors
    public Enemy(Position pos) {
        this.pos       = pos;
        this.finder    = new BFSPathFinder();
        this.direction = Game.Direction.NONE;
        this.visualRow = pos.getRow();
        this.visualCol = pos.getCol();
    }
    //with move alghoritm
    public Enemy(Position pos, BFSPathFinder finder) {
        this.pos       = pos;
        this.finder    = finder;
        this.direction = Game.Direction.NONE;
        this.visualRow = pos.getRow();
        this.visualCol = pos.getCol();
    }

    //getter methods
    public double getVisualRow()     { return visualRow; }
    public double getVisualCol()     { return visualCol; }
    public Position getPos()    { return pos; }
    public Game.Direction getDirection(){ return direction; }

    public void moveTarget(Player player, MapData mapData) {
        //Determine the target cell based on the ghost's behaviour
        Position target = abc(player, mapData);
        if (target == null) return;
        //Calculate the full path from the current position to the target
        java.util.ArrayList<Position> path =
                finder.getFullShortestPath(pos, target, mapData);

        // path[0] == current pos; path[1] == first step to take.Path must contain next pos.and current.
        if (path == null || path.size() < 2) return;

        Position nextPos = path.get(1);
        this.direction = DirectionFromPositions(pos, nextPos);
        this.pos       = nextPos;
    }

    protected Game.Direction DirectionFromPositions(Position from, Position to) {
        //Calculating the row and column change
        int dr = to.getRow() - from.getRow();
        int dc = to.getCol() - from.getCol();
        //check all possible Directions to find the one matching
        for (Game.Direction dir : Game.Direction.values()) {
            if (dir.getDRow() == dr && dir.getDCol() == dc) {
                return dir;
            }
        }
        // Fallback if the 'to' position is not adjacent or is the same as 'from'
        return Game.Direction.NONE;
    }

    // Each subclass returns the grid cell it is currently targeting.
    public abstract Position abc(Player player, MapData mapData);

    //Returns true when the position has fully caught up with the wanted position.
    public boolean isAligned() {
        return Math.abs(visualRow - pos.getRow()) < ALIGN_THRESHOLD
                && Math.abs(visualCol - pos.getCol()) < ALIGN_THRESHOLD;
    }

    //position of the object changes frame by frame to the wanted position smoothly.
    public void changePosition() {
        double targetRow = pos.getRow();
        double targetCol = pos.getCol();
        //continue until the wanted row
        if (visualRow < targetRow)
            visualRow = Math.min(visualRow + VISUAL_SPEED, targetRow);
        else if (visualRow > targetRow)
            visualRow = Math.max(visualRow - VISUAL_SPEED, targetRow);
        //continue until the wanted column
        if (visualCol < targetCol)
            visualCol = Math.min(visualCol + VISUAL_SPEED, targetCol);
        else if (visualCol > targetCol)
            visualCol = Math.max(visualCol - VISUAL_SPEED, targetCol);
    }

    //eveything goes back the first moment
    public void resetPositions(Position startPos) {
        this.pos       = startPos;
        this.visualRow = startPos.getRow();
        this.visualCol = startPos.getCol();
        this.direction = Game.Direction.NONE;
    }
}