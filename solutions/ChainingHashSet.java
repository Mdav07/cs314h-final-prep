import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * A hash set that resolves collisions with closed addressing (chaining).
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

    // ===================== SOLUTIONS =====================

    //Mod first, then abs, so a negative hash code still gives a legal index
    int indexFor(Object val) {
        return Math.abs(val.hashCode() % con.length);
    }

    //Make the bucket on first use, skip duplicates, grow when the table gets too full
    public boolean add(E val) {
        if (contains(val)) {
            return false;
        }
        int index = indexFor(val);
        if (con[index] == null) {
            con[index] = new LinkedList<>();
        }
        con[index].add(val);
        size++;
        if ((double) size / con.length > LOAD_LIMIT) {
            resize();
        }
        return true;
    }

    //Only one bucket can hold val
    public boolean contains(Object val) {
        List<E> bucket = con[indexFor(val)];
        return bucket != null && bucket.contains(val);
    }

    //Remove from its bucket and null the bucket if that emptied it
    public boolean remove(Object val) {
        int index = indexFor(val);
        if (con[index] == null || !con[index].remove(val)) {
            return false;
        }
        if (con[index].isEmpty()) {
            con[index] = null;
        }
        size--;
        return true;
    }

    //Every element has to be rehashed: its index depends on con.length
    @SuppressWarnings("unchecked")
    private void resize() {
        List<E>[] old = con;
        con = (List<E>[]) new List[old.length * 2];
        for (List<E> bucket : old) {
            if (bucket != null) {
                for (E val : bucket) {
                    int index = indexFor(val);
                    if (con[index] == null) {
                        con[index] = new LinkedList<>();
                    }
                    con[index].add(val);
                }
            }
        }
    }

    public Iterator<E> iterator() {
        return new HIterator();
    }

    //Counts down the elements left so hasNext is O(1); walks buckets with each bucket's own iterator
    private class HIterator implements Iterator<E> {
        private int remaining = size;
        private int bucketIndex = -1;
        private Iterator<E> bucketIterator;

        public boolean hasNext() {
            return remaining > 0;
        }

        public E next() {
            if (bucketIterator == null || !bucketIterator.hasNext()) {
                bucketIndex++;
                while (con[bucketIndex] == null) {
                    bucketIndex++;
                }
                bucketIterator = con[bucketIndex].iterator();
            }
            remaining--;
            return bucketIterator.next();
        }

        public void remove() {
            bucketIterator.remove();
            size--;
            if (con[bucketIndex].isEmpty()) {
                con[bucketIndex] = null;
            }
        }
    }
}
