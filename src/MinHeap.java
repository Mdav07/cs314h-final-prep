import java.util.NoSuchElementException;

/**
 * TOPIC 4: HEAPS                   run:  ./test.sh MinHeap
 * Lesson: lessons/04-heaps.md (read it first)
 *
 * A binary MIN heap stored in an array with index 0 unused, exactly like lecture.
 *   - Shape: complete binary tree, so it packs into the array with no gaps.
 *   - Order: every parent <= its children. The smallest value is always con[1].
 *
 *   For the node at index i:   left child = 2i,   right child = 2i + 1,   parent = i / 2
 *
 * Exam rules: only native arrays and compareTo. No ArrayList, no java.util.PriorityQueue.
 * You may write private helpers.
 */
public class MinHeap<E extends Comparable<? super E>> {
    static final int INITIAL_CAPACITY = 4;

    E[] con;
    int size;

    @SuppressWarnings("unchecked")
    public MinHeap() {
        con = (E[]) new Comparable[INITIAL_CAPACITY + 1];
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // The heap's array from index 1 to size, like the lecture slides: "[3, 5, 4, 15, 7]"
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 1; i <= size; i++) {
            if (i > 1) {
                sb.append(", ");
            }
            sb.append(con[i]);
        }
        return sb.append("]").toString();
    }

    // Lets the tests look at the raw array. (A test reading con directly through a MinHeap<Integer>
    // would crash: Java casts the Comparable[] to Integer[]. Same trap as any generic array.)
    Object slot(int index) {
        return con[index];
    }

    int arrayLength() {
        return con.length;
    }

    // ===================== YOUR CODE =====================

    /** 4a. Returns the smallest element without removing it. NoSuchElementException if empty. O(1). */
    public E peek() {
        return null; // TODO
    }

    /**
     * 4b. Adds val ("bubble up" / percolate up). O(log N).
     *   1. If the array is full (size == con.length - 1), make a new array twice as long and copy
     *      indices 1..size. Generic arrays: (E[]) new Comparable[newLength]
     *   2. Put val at index size + 1.
     *   3. While val is smaller than its parent, move up.
     *
     * Lecture example: adding 3, 7, 4, 15, 10, 8, 21, 30, 17, 12 then 5 gives
     *   [3, 5, 4, 15, 7, 8, 21, 30, 17, 12, 10]
     * Slicker version (fewer writes): instead of swapping each step, slide the parent down into the
     * hole and only write val once at the end.
     */
    public void add(E val) {
        // TODO
    }

    /**
     * 4c. Removes and returns the smallest element ("bubble down" / percolate down). O(log N).
     * NoSuchElementException if empty.
     *   1. Save con[1]. Move con[size] to index 1, null out the old slot, size--.
     *   2. While the moved value is bigger than its SMALLER child, swap with that child.
     *      Careful: a node can have a left child but no right child (check 2i + 1 <= size).
     *
     * Lecture example: removing from [3, 5, 4, 15, 7, 8, 21, 30, 17, 12, 10] returns 3 and leaves
     *   [4, 5, 8, 15, 7, 10, 21, 30, 17, 12]
     */
    public E remove() {
        return null; // TODO
    }

    /**
     * 4d. CHALLENGE. Build a heap from an array in O(N), not O(N log N).
     * Copy data into con starting at index 1, set size, then for i from size / 2 down to 1,
     * percolate con[i] down. (Leaves are already heaps; you fix each parent bottom-up.)
     * You'll want the percolate-down loop from remove() as a private helper.
     *   heapify([9, 8, 7, 6, 5, 4, 3, 2, 1]) gives [1, 2, 3, 6, 5, 4, 7, 8, 9]
     * Tradeoff question: why is this O(N) when N calls to add() would be O(N log N)?
     * (Most nodes are near the bottom and barely move.)
     */
    public static <E extends Comparable<? super E>> MinHeap<E> heapify(E[] data) {
        return new MinHeap<>(); // TODO
    }
}
