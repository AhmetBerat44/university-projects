/**
 * Represents the Pac-Man player.
 * Handles input buffering, logical grid movement, visual smooth-sliding,
 * score tracking and animation state.
 */
public class Player {

    // Visual approach speed — faster than enemies
    private static final double VISUAL_SPEED = 0.10;

    // Grid-alignment for enhanced game logic.
    private static final double ALIGN_THRESHOLD = 0.05;

    private Position pos;
    private int score;

    private Game.Direction currentDirection;
    private Game.Direction requestedDirection;

    private double visualRow;
    private double visualCol;

    private boolean moving;


    // Constructor of pac-man
    public Player(Position pos) {
        this.currentDirection  = Game.Direction.NONE;
        this.requestedDirection = Game.Direction.NONE;
        this.pos       = pos;
        this.score     = 0;
        this.visualRow = pos.getRow();
        this.visualCol = pos.getCol();
        this.moving    = false;
    }

    // Getters methods
    public boolean isMoving()                    { return moving; }
    public Position getPos()                     { return pos; }
    public Game.Direction getCurrentDirection()  { return currentDirection; }
    public Game.Direction getRequestedDirection(){ return requestedDirection; }
    public double getVisualRow()                 { return visualRow; }
    public double getVisualCol()                 { return visualCol; }
    public int getScore()                        { return score; }

    // Setters methods
    public void setMoving(boolean moving)                        { this.moving = moving; }
    public void setPos(Position pos)                             { this.pos = pos; }
    public void setCurrentDirection(Game.Direction dir)          { this.currentDirection = dir; }
    public void setRequestedDirection(Game.Direction dir)        { this.requestedDirection = dir; }
    public void addScore(int points)                             { this.score += points; }

    //returns true if pac-man perfectly aligned to the tile in the game.
    public boolean Aligning() {
        return Math.abs(visualRow - pos.getRow()) < ALIGN_THRESHOLD
                && Math.abs(visualCol - pos.getCol()) < ALIGN_THRESHOLD;
    }

    //important to move smoothly during the game in per frame.
    public void updateposition() {
        double targetRow = pos.getRow();
        double targetCol = pos.getCol();
        // Handle vertical movement: increment/decrement visualRow until it matches targetRow
        if (visualRow < targetRow)
            visualRow = Math.min(visualRow + VISUAL_SPEED, targetRow);
        else if (visualRow > targetRow)
            visualRow = Math.max(visualRow - VISUAL_SPEED, targetRow);
        // Handle horizontal movement: increment/decrement visualCol until it matches targetCol
        if (visualCol < targetCol)
            visualCol = Math.min(visualCol + VISUAL_SPEED, targetCol);
        else if (visualCol > targetCol)
            visualCol = Math.max(visualCol - VISUAL_SPEED, targetCol);
    }

    //resets everything(score,characters positions...) to the first moment of the game
    public void resetAll(Position startPos) {
        this.pos              = startPos;
        this.visualRow        = startPos.getRow();
        this.visualCol        = startPos.getCol();
        this.currentDirection  = Game.Direction.NONE;
        this.requestedDirection = Game.Direction.NONE;
        this.moving           = false;
        this.score            = 0;
    }
}