
//Blinky-> the Closest-Corner Enemy (red ghost).
//Targeting strategy: scans all predefined map corners and moves toward whichever corner is currently closest to Pac-Man

public class Blinky extends Enemy {

    public Blinky(Position pos) {
        super(pos);
    }

    public Blinky(Position pos, BFSPathFinder finder) {
        super(pos, finder);
    }
     //this method returns the map corner closest to Pac-Man's current position.
    @Override
    public Position abc(Player player, MapData mapData) {
        Position[] corners   = mapData.getCorners();
        Position   playerPos = player.getPos();

        Position closestCorner = null;
        double   minDistance       = Double.MAX_VALUE;

        for (Position corner : corners) {
            // indicates closest distance from Pac-Man to this corner
            double dist = Math.abs(corner.getRow() - playerPos.getRow())
                    + Math.abs(corner.getCol() - playerPos.getCol());

            if (dist < minDistance) {
                minDistance       = dist;
                closestCorner = corner;
            }
        }
        return closestCorner;
    }
}