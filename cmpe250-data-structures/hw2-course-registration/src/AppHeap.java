/**
 * Binary heap of applications with O(log n) removal of an arbitrary element.
 *
 * Each application stores its own index inside the heap, so removing a student
 * who drops a course does not require a linear search.
 *
 * When {@code maxMode} is true the strongest application is on top (waiting list);
 * otherwise the weakest one is on top (enrolled list).
 */
public class AppHeap {

    private final boolean maxMode;
    private Application[] items = new Application[4];
    private int size;

    AppHeap(boolean maxMode) {
        this.maxMode = maxMode;
    }

    int size() {
        return size;
    }

    boolean isEmpty() {
        return size == 0;
    }

    Application peek() {
        return size == 0 ? null : items[0];
    }

    /** True when {@code a} must sit above {@code b} in this heap. */
    private boolean above(Application a, Application b) {
        return maxMode ? Application.stronger(a, b) : Application.stronger(b, a);
    }

    void add(Application a) {
        if (size == items.length) {
            Application[] bigger = new Application[size << 1];
            System.arraycopy(items, 0, bigger, 0, size);
            items = bigger;
        }
        items[size] = a;
        a.heapIndex = size;
        size++;
        siftUp(size - 1);
    }

    /** Removes and returns the element on top, or null when the heap is empty. */
    Application poll() {
        if (size == 0) {
            return null;
        }
        Application top = items[0];
        removeAt(0);
        return top;
    }

    /** Removes the given application; it must currently belong to this heap. */
    void remove(Application a) {
        removeAt(a.heapIndex);
    }

    private void removeAt(int index) {
        items[index].heapIndex = -1;
        size--;
        Application moved = items[size];
        items[size] = null;
        if (index == size) {
            return;
        }
        items[index] = moved;
        moved.heapIndex = index;
        // The moved element may belong either higher or lower in the heap.
        siftDown(index);
        if (items[index] == moved) {
            siftUp(index);
        }
    }

    private void siftUp(int index) {
        Application value = items[index];
        while (index > 0) {
            int parent = (index - 1) >>> 1;
            if (!above(value, items[parent])) {
                break;
            }
            items[index] = items[parent];
            items[index].heapIndex = index;
            index = parent;
        }
        items[index] = value;
        value.heapIndex = index;
    }

    private void siftDown(int index) {
        Application value = items[index];
        int half = size >>> 1;
        while (index < half) {
            int child = (index << 1) + 1;
            int right = child + 1;
            if (right < size && above(items[right], items[child])) {
                child = right;
            }
            if (!above(items[child], value)) {
                break;
            }
            items[index] = items[child];
            items[index].heapIndex = index;
            index = child;
        }
        items[index] = value;
        value.heapIndex = index;
    }

    /** Copies the contents into a fresh array (heap order, not sorted). */
    Application[] toArray() {
        Application[] copy = new Application[size];
        System.arraycopy(items, 0, copy, 0, size);
        return copy;
    }
}
