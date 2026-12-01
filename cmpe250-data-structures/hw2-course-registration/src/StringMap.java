/**
 * Minimal hash map from String keys to Object values.
 * Separate chaining with power-of-two capacity; cached hash codes.
 * Written from scratch because java.util collections (except ArrayList) are forbidden.
 */
public class StringMap {

    /** One bucket entry of the chain. */
    static final class Entry {
        final String key;
        final int hash;
        Object value;
        Entry next;

        Entry(String key, int hash, Object value, Entry next) {
            this.key = key;
            this.hash = hash;
            this.value = value;
            this.next = next;
        }
    }

    private Entry[] table;
    private int mask;
    private int size;
    private int threshold;

    public StringMap() {
        this(16);
    }

    public StringMap(int initialCapacity) {
        int cap = 16;
        while (cap < initialCapacity) {
            cap <<= 1;
        }
        table = new Entry[cap];
        mask = cap - 1;
        threshold = (int) (cap * 0.75);
    }

    /** Spreads the String hash so that low bits are well distributed. */
    private static int spread(String key) {
        int h = key.hashCode();
        h ^= (h >>> 16);
        return h & 0x7fffffff;
    }

    public Object get(String key) {
        int h = spread(key);
        Entry e = table[h & mask];
        while (e != null) {
            if (e.hash == h && e.key.equals(key)) {
                return e.value;
            }
            e = e.next;
        }
        return null;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    /** Inserts or overwrites; returns the previous value or null. */
    public Object put(String key, Object value) {
        int h = spread(key);
        int i = h & mask;
        Entry e = table[i];
        while (e != null) {
            if (e.hash == h && e.key.equals(key)) {
                Object old = e.value;
                e.value = value;
                return old;
            }
            e = e.next;
        }
        table[i] = new Entry(key, h, value, table[i]);
        size++;
        if (size > threshold) {
            resize();
        }
        return null;
    }

    /** Inserts only when the key is absent; returns true when inserted. */
    public boolean putIfAbsent(String key, Object value) {
        int h = spread(key);
        int i = h & mask;
        Entry e = table[i];
        while (e != null) {
            if (e.hash == h && e.key.equals(key)) {
                return false;
            }
            e = e.next;
        }
        table[i] = new Entry(key, h, value, table[i]);
        size++;
        if (size > threshold) {
            resize();
        }
        return true;
    }

    public int size() {
        return size;
    }

    private void resize() {
        Entry[] old = table;
        int newCap = old.length << 1;
        Entry[] next = new Entry[newCap];
        int newMask = newCap - 1;
        for (int i = 0; i < old.length; i++) {
            Entry e = old[i];
            while (e != null) {
                Entry n = e.next;
                int j = e.hash & newMask;
                e.next = next[j];
                next[j] = e;
                e = n;
            }
        }
        table = next;
        mask = newMask;
        threshold = (int) (newCap * 0.75);
    }
}
