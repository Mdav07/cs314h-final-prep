import java.util.NoSuchElementException;

/**
 * A binary min heap stored in an array, index 0 unused (like lecture).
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

    // ===================== SOLUTIONS =====================

    //Smallest is always at index 1
    public E peek() {
        if (size == 0) {
            throw new NoSuchElementException("heap is empty");
        }
        return con[1];
    }

    //Put val in the next open spot and slide bigger parents down until it fits
    @SuppressWarnings("unchecked")
    public void add(E val) {
        if (size + 1 == con.length) {
            E[] larger = (E[]) new Comparable[con.length * 2];
            for (int i = 1; i <= size; i++) {
                larger[i] = con[i];
            }
            con = larger;
        }
        size++;
        int child = size;
        while (child > 1 && val.compareTo(con[child / 2]) < 0) {
            con[child] = con[child / 2];
            child = child / 2;
        }
        con[child] = val;
    }

    //Move the last element to the root and slide it down past its smaller child
    public E remove() {
        if (size == 0) {
            throw new NoSuchElementException("heap is empty");
        }
        E result = con[1];
        con[1] = con[size];
        con[size] = null;
        size--;
        if (size > 0) {
            percolateDown(1);
        }
        return result;
    }

    private void percolateDown(int index) {
        E val = con[index];
        boolean done = false;
        while (!done && index * 2 <= size) {
            int child = index * 2;
            if (child + 1 <= size && con[child + 1].compareTo(con[child]) < 0) {
                child++;
            }
            if (con[child].compareTo(val) < 0) {
                con[index] = con[child];
                index = child;
            } else {
                done = true;
            }
        }
        con[index] = val;
    }

    //Copy everything in, then fix subtrees from the last parent up to the root: O(N) total
    @SuppressWarnings("unchecked")
    public static <E extends Comparable<? super E>> MinHeap<E> heapify(E[] data) {
        MinHeap<E> heap = new MinHeap<>();
        heap.con = (E[]) new Comparable[Math.max(data.length, INITIAL_CAPACITY) + 1];
        for (int i = 0; i < data.length; i++) {
            heap.con[i + 1] = data[i];
        }
        heap.size = data.length;
        for (int i = heap.size / 2; i >= 1; i--) {
            heap.percolateDown(i);
        }
        return heap;
    }
}
