import java.util.ArrayList;

/** One search session: the stored result list of a Search command. */
public class Session {
    String searchID;
    boolean open;                                        // gets false after Close
    ArrayList<House> houses = new ArrayList<>();         // results in ranked order
    ArrayList<Integer> versions = new ArrayList<>();     // each house's version at search time

    Session(String searchID) {
        this.searchID = searchID;
        this.open = true;
    }
}