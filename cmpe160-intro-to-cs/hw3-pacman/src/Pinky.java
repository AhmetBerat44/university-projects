//Pinky->Always chase pac-man(pink ghost).
public class Pinky extends Enemy {
    //First Position
    public Pinky(Position position) {
        super(position);
    }
    //Position with move alghoritm.
    public Pinky(Position position, BFSPathFinder finder) {
        super(position, finder);
    }

    //gives pac-man exact location.
    @Override
    public Position abc(Player player, MapData mapData) {
        return player.getPos();
    }
}