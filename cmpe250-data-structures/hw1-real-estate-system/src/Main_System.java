import java.util.ArrayList;

/**
 * Core of the real estate system. Keeps houses in a hash map ,
 * an AVL tree (ranked search and range sums) and a table of search sessions.
 */
public class Main_System {
    private AvlTree tree = new AvlTree();             // active houses, ordered by price/size/arrival
    private Myhashmap system = new Myhashmap();       // all houses added (including retired ones)
    private SessionTable sessions = new SessionTable(); // search sessions by SearchID
    private int Count = 0;                            // number of active houses


    // Registers a new house. Fails if the ID was  used (active or retired).
    public String add(String id, int price, int size) {
        House h = new House(id, price, size);
        // push returns false for a duplicate ID, including removed/sold ones
        if (system.push(h)) {
            Count++;
            tree.insert(h);
            return "House " + id + " Added Successfully";
        }
        return "ERROR";
    }

    // Removes an active house from the tree and retires its ID.
    public String remove(String id) {
        int index = system.finder(id);
        if (index == -1) {
            return "ERROR";
        }
        else {
            House m = system.getHouse(index);
            tree.delete(m);
            m.isActive = false;
            Count--;
            return "House " + id + " Removed Successfully";
        }
    }

    /**
     * Changes the price of an active house. The house is deleted and reinserted
     * so it takes a new position in the ordering, as if newly added.
     */
    public String Update(String id, int newPrice) {
        int index = system.finder(id);
        if (index == -1) {
            return "ERROR";
        }
        House h = system.getHouse(index);
        if (h.getV() == newPrice) {
            return "ERROR";
        }
        else {
            // Delete must happen before setV, since the tree locates the node by the old price
            tree.delete(h);
            h.setV(newPrice);
            tree.insert(h);
            return "House " + id + " Updated Successfully";
        }
    }

    /** Returns the number of active houses. */
    public String Count() {
        return "Count : " + Count;
    }

    /**
     * Collects up to 'number' houses in priority order (P1 to P4) and stores them,
     * with their versions at search time, in a session under 'sid'.
     */
    public String search(String sid, int maxPrice, int minSize, int number) {
        Session s = sessions.finder(sid);
        // A session with this ID is still open
        if (s != null && s.open) return "ERROR";
        if (Count == 0) return "ERROR";

        ArrayList<House> output = new ArrayList<>();
        ArrayList<Integer> pools = new ArrayList<>(); // priority pool (1-4) of each result
        tree.search(maxPrice, minSize, number, output, pools);

        // Open (or reopen) the session and save results; versions let Buy detect later updates
        s = sessions.open_session(sid);
        String result = "";
        for (int i = 0; i < output.size(); i++) {
            House h = output.get(i);
            s.houses.add(h);
            s.versions.add(h.version);
            if (i > 0) result += "\n";
            result += h.getID() + " " + h.getV() + " " + h.getS() + " P" + pools.get(i);
        }
        return result;
    }

    /**
     * Buys the house at 'index' of a stored search result. Fails if the session is
     * closed, the index is invalid, or the house was updated, removed or sold since.
     */
    public String buy(String sid, int index) {
        Session s = sessions.finder(sid);
        if (s == null || !s.open) return "ERROR";
        if (index < 0 || index >= s.houses.size()) return "ERROR";
        House h = s.houses.get(index);
        // A changed version means the house was updated after the search
        if (!h.isActive || h.version != s.versions.get(index)) return "ERROR";
        tree.delete(h);
        h.isActive = false;
        Count--;
        return "House " + h.getID() + " Sold";
    }

    /** Closes an open search session and discards its stored results. */
    public String close(String sid) {
        Session s = sessions.finder(sid);
        if (s == null || !s.open) return "ERROR";
        s.open = false;
        s.houses.clear();
        s.versions.clear();
        return "Search " + sid + " Closed";
    }

    /** Sums the prices of active houses with price <= maxPrice and size >= minSize. */
    public String getTotalPrice(int maxPrice, int minSize) {
        long total = tree.getTotalPriceRange(maxPrice, minSize);
        return "TotalPrice is " + total;
    }
}