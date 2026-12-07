import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * TOPIC 5: HASH TABLES, CHAINING   run:  ./test.sh ChainingHashSet
 * Lesson: lessons/05-hash-tables.md (read it first)
 *
 * A hash set using closed addressing (chaining), set up like your practice exam's HashTable314:
 *   - con[i] is a List holding every element whose index is i, or null if that bucket is empty
 *   - index for a value = |hashCode % con.length|
 *   - load factor = size / con.length; when it goes ABOVE LOAD_LIMIT (0.75), double the table
 *
 * Exam rules: buckets are LinkedLists; on a bucket you may use add, remove, contains, isEmpty,
 * size and iterator. You may add private helpers. No other data structures.
 * Tests use Integers: Integer.hashCode() is just the int itself, so you can predict every index.
 */
public class ChainingHashSet<E> implements Iterable<E> {
    static final int INITIAL_CAPACITY = 10;
    static final double LOAD_LIMIT = 0.75;

    // con[i] is the bucket for index i, or null if that bucket is empty.
    List<E>[] con;
    int size;

    @SuppressWarnings("unchecked")
    public ChainingHashSet() {
        con = (List<E>[]) new List[INITIAL_CAPACITY];
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public int size() {
        return size;
    }

    public int capacity() {
        return con.length;
    }

    // ===================== YOUR CODE =====================

    /**
     * 5a. The bucket index for val.
     *   With con.length 10:  13 -> 3,   -7 -> 7,   20 -> 0
     * Trap 1: hashCode() can be negative, and in Java -7 % 10 is -7. Index -7 crashes.
     * Trap 2: Math.abs(hashCode()) % length looks fine but Math.abs(Integer.MIN_VALUE) is still
     *         negative. Do the % first, then Math.abs.
     */
    int indexFor(Object val) {
        return 0; // TODO
    }

    /**
     * 5b. Adds val if it is not already present. Returns true if added. Average O(1).
     * Create the bucket the first time something lands there.
     * AFTER adding, if (double) size / con.length > LOAD_LIMIT, call resize().
     */
    public boolean add(E val) {
        return false; // TODO
    }

    /** 5c. True if val is in the set. Only ONE bucket can contain it. Average O(1). */
    public boolean contains(Object val) {
        return false; // TODO
    }

    /**
     * 5d. Removes val if present. Returns true if removed. Average O(1).
     * If that leaves the bucket empty, set it back to null (an empty bucket is always null here).
     */
    public boolean remove(Object val) {
        return false; // TODO
    }

    /**
     * 5e. Doubles con.length and REHASHES every element.
     * You can't just copy buckets across: 13 is at index 3 when the length is 10, but index 13
     * when it's 20. Every element's index depends on con.length.
     * Generic array: (List<E>[]) new List[newLength]
     */
    private void resize() {
        // TODO
    }

    public Iterator<E> iterator() {
        return new HIterator();
    }

    /**
     * 5f. THE PRACTICE EXAM QUESTION (Hash Tables Question.pdf). Try it here before reading the answer.
     * An iterator over every element, bucket by bucket.
     *   - hasNext() must be O(1) and must not change the iterator's state.
     *     (So it can't go searching for the next non-null bucket. What could you count instead?)
     *   - next(): if you have no bucket iterator yet, or it's used up, move forward to the next
     *     non-null bucket and get its iterator. Assume next() is only called when hasNext() is true.
     *   - remove(): removes the element last returned by next(). Keep size right and set the
     *     bucket to null if it became empty. Assume it's called at most once per next().
     * You may add fields and a constructor here. The only new objects allowed are bucket iterators.
     */
    private class HIterator implements Iterator<E> {
        // TODO: fields

        public boolean hasNext() {
            return false; // TODO
        }

        public E next() {
            return null; // TODO
        }

        public void remove() {
            // TODO
        }
    }
}
