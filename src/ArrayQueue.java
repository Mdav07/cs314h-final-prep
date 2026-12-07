import java.util.NoSuchElementException;

/**
 * TOPIC 11a: A FIXED-SIZE CIRCULAR QUEUE            run:  ./test.sh ArrayQueue
 * Lesson: lessons/11-midterm-topics.md (the "Circular queue" section)
 *
 * The midterm's queue question, again. A first-in-first-out queue in an array whose length is
 * fixed in the constructor. Rules (same as the exam):
 *  - enqueue and dequeue are O(1) WORST case. No shifting elements, no loops.
 *  - Never resize or replace con after the constructor. Don't create any other arrays or objects
 *    (except the exceptions you throw).
 *  - The queue may hold null, so "is this slot null?" can't tell you whether it's empty.
 *  - enqueue on a full queue: IllegalStateException. dequeue/peek on an empty one: NoSuchElementException.
 *
 * Hint: the front doesn't have to stay at index 0. Keep the front's index and the size;
 * the back is then (front + size) % con.length. Draw capacity 3 and do 5 enqueue/dequeue pairs.
 */
public class ArrayQueue<E> {
    private E[] con;
    // TODO: declare the other fields you need (two ints is enough)

    /**
     * 11a-1. Make con an array of length capacity and set up your fields.
     * `new E[capacity]` does NOT compile in Java (generic array creation). How do you make one?
     * (Look at how MinHeap or ChainingHashSet does it.)
     */
    public ArrayQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException();
        }
        // TODO
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public int capacity() {
        return con.length;
    }

    // How many array slots hold something. Dequeue should null out the slot it empties,
    // so the queue doesn't keep removed objects alive (the tests check this).
    public int slotsInUse() {
        int count = 0;
        for (E e : con) {
            if (e != null) {
                count++;
            }
        }
        return count;
    }

    // ===================== YOUR CODE =====================

    /** 11a-2. Number of elements in the queue. O(1). */
    public int size() {
        return 0; // TODO
    }

    /** 11a-3. O(1). Remember: the queue may hold null. */
    public boolean isEmpty() {
        return false; // TODO
    }

    /** 11a-4. Add to the back. O(1). IllegalStateException if full. */
    public void enqueue(E value) {
        // TODO
    }

    /** 11a-5. Remove and return the front. O(1). NoSuchElementException if empty. Null out its slot. */
    public E dequeue() {
        return null; // TODO
    }

    /** 11a-6. Return the front without removing it. O(1). NoSuchElementException if empty. */
    public E peek() {
        return null; // TODO
    }
}
