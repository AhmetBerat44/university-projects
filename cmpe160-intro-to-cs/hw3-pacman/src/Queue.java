import java.util.ArrayList;
public class Queue<T> {
    private ArrayList<T> list;

   //constructor of empty queue
    public Queue() {
        list = new ArrayList<>();
    }

    //Returns true if the queue has no elements.
    public boolean isEmpty() {
        return list.isEmpty();
    }

    //Returns the number of elements in the queue.
    public int size() {
        return list.size();
    }

    //Adds an element to the back of the queue.
    public void addQueue(T item) {
        list.add(item);
    }

    public T deletequeue() {
        //throws an exception if queue is empty.
        if (isEmpty()) {
            throw new java.util.NoSuchElementException("Queue is empty.");
        }
        //Removes and returns the front element.
        return list.remove(0);
    }
}