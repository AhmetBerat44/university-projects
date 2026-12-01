import java.util.ArrayList;

/**
 * The active schedule of a student, stored as a treap keyed by (day, start time).
 *
 * Two sessions of one schedule can never share the same (day, start) key: such a
 * pair always conflicts, so the second application is rejected before insertion.
 * That makes the key a total order and lets "already applied" be answered by a
 * single lookup, because a course occupies exactly the key (course.day, course.start).
 */
public final class Schedule {

    private Schedule() {
    }

    /** Deterministic xorshift state used for treap priorities. */
    private static int randomState = 0x9E3779B9;

    static int nextPriority() {
        int x = randomState;
        x ^= x << 13;
        x ^= x >>> 17;
        x ^= x << 5;
        randomState = x;
        return x;
    }

    private static int compare(int day1, int start1, int day2, int start2) {
        if (day1 != day2) {
            return day1 - day2;
        }
        return start1 - start2;
    }

    /** Returns the application occupying exactly (day, start), or null. */
    static Application find(Application node, int day, int start) {
        while (node != null) {
            int c = compare(day, start, node.course.day, node.course.start);
            if (c == 0) {
                return node;
            }
            node = c < 0 ? node.left : node.right;
        }
        return null;
    }

    /** Largest entry whose key is strictly smaller than (day, start). */
    static Application predecessor(Application node, int day, int start) {
        Application best = null;
        while (node != null) {
            if (compare(node.course.day, node.course.start, day, start) < 0) {
                best = node;
                node = node.right;
            } else {
                node = node.left;
            }
        }
        return best;
    }

    /** Smallest entry whose key is strictly larger than (day, start). */
    static Application successor(Application node, int day, int start) {
        Application best = null;
        while (node != null) {
            if (compare(node.course.day, node.course.start, day, start) > 0) {
                best = node;
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return best;
    }

    /** Inserts a new application; the key must not be present yet. */
    static Application insert(Application root, Application node) {
        if (root == null) {
            return node;
        }
        int c = compare(node.course.day, node.course.start, root.course.day, root.course.start);
        if (c < 0) {
            root.left = insert(root.left, node);
            if (root.left.priority > root.priority) {
                root = rotateRight(root);
            }
        } else {
            root.right = insert(root.right, node);
            if (root.right.priority > root.priority) {
                root = rotateLeft(root);
            }
        }
        return root;
    }

    /** Removes the entry with the given key, if present. */
    static Application delete(Application root, int day, int start) {
        if (root == null) {
            return null;
        }
        int c = compare(day, start, root.course.day, root.course.start);
        if (c < 0) {
            root.left = delete(root.left, day, start);
        } else if (c > 0) {
            root.right = delete(root.right, day, start);
        } else {
            Application merged = merge(root.left, root.right);
            root.left = null;
            root.right = null;
            return merged;
        }
        return root;
    }

    private static Application merge(Application a, Application b) {
        if (a == null) {
            return b;
        }
        if (b == null) {
            return a;
        }
        if (a.priority > b.priority) {
            a.right = merge(a.right, b);
            return a;
        }
        b.left = merge(a, b.left);
        return b;
    }

    private static Application rotateRight(Application root) {
        Application left = root.left;
        root.left = left.right;
        left.right = root;
        return left;
    }

    private static Application rotateLeft(Application root) {
        Application right = root.right;
        root.right = right.left;
        right.left = root;
        return right;
    }

    /** Appends the schedule to {@code out} in chronological order. */
    static void inOrder(Application root, ArrayList<Application> out) {
        if (root == null) {
            return;
        }
        inOrder(root.left, out);
        out.add(root);
        inOrder(root.right, out);
    }
}
