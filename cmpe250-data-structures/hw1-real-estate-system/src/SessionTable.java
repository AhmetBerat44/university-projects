/**
 * Hash table of search sessions keyed by SearchID, using open addressing
 * with linear probing. Closed sessions stay in the table so their slot (and
 * probe chain) remains valid and the same SearchID can be reused later.
 */
public class SessionTable {
    private final Session[] session_table = new Session[CAPACITY];
    private static final int CAPACITY = 1000003; // prime table size

    /**
     * Opens a session for the given ID. If the ID was used before, the old
     * session object is reset and reopened; otherwise a new one is created.
     */
    public Session open_session(String id) {
        int a = hash(id);
        // Probe until an empty slot or the session with this ID is found
        while (session_table[a] != null) {
            if (session_table[a].searchID.equals(id)) {
                Session s = session_table[a];
                s.houses.clear();
                s.versions.clear();
                s.open = true;
                return s;
            }
            a = (a + 1) % CAPACITY;
        }
        session_table[a] = new Session(id);
        return session_table[a];
    }

    /** Horner method(base 31) for ID, mapped into the table range. */
    private int hash(String id) {
        int h = 0;
        for (int i = 0; i < id.length(); i++) h = id.charAt(i) + 31 * h;
        // Mask the sign bit so the index is never negative
        return (h & 0x7fffffff) % CAPACITY;
    }

    /** Returns the session with this ID (open or closed), or null if none exists. */
    public Session finder(String id) {
        int id_hash = hash(id);
        // An empty slot ends the probe chain, so the ID is not in the table
        while (session_table[id_hash] != null) {
            if (session_table[id_hash].searchID.equals(id)) return session_table[id_hash];
            id_hash = (id_hash + 1) % CAPACITY;
        }
        return null;
    }
}