/**
 * A hash set that resolves collisions with open addressing and linear probing.
 */
public class ProbingHashSet<E> {
    static final int INITIAL_CAPACITY = 10;
    static final double LOAD_LIMIT = 0.5;

    // Marks a slot whose element was removed. Not the same as null (never used).
    static final Object BLANK = new Object();

    // Each slot is null (never used), BLANK (used, then removed), or an element.
    Object[] table;
    int size;

    public ProbingHashSet() {
        table = new Object[INITIAL_CAPACITY];
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public int size() {
        return size;
    }

    public int capacity() {
        return table.length;
    }

    // ===================== SOLUTIONS =====================

    //Same as chaining: mod first, then abs
    int indexFor(Object val) {
        return Math.abs(val.hashCode() % table.length);
    }

    //Probe until null; BLANKs don't stop the search because val might be further along
    public boolean contains(Object val) {
        int index = indexFor(val);
        for (int probes = 0; probes < table.length && table[index] != null; probes++) {
            if (table[index] != BLANK && table[index].equals(val)) {
                return true;
            }
            index = (index + 1) % table.length;
        }
        return false;
    }

    //Check for a duplicate first, then drop it in the first null OR BLANK slot
    public boolean add(E val) {
        if (contains(val)) {
            return false;
        }
        int index = indexFor(val);
        while (table[index] != null && table[index] != BLANK) {
            index = (index + 1) % table.length;
        }
        table[index] = val;
        size++;
        if ((double) size / table.length > LOAD_LIMIT) {
            resize();
        }
        return true;
    }

    //Leave a BLANK behind so later probes don't stop early
    public boolean remove(Object val) {
        int index = indexFor(val);
        for (int probes = 0; probes < table.length && table[index] != null; probes++) {
            if (table[index] != BLANK && table[index].equals(val)) {
                table[index] = BLANK;
                size--;
                return true;
            }
            index = (index + 1) % table.length;
        }
        return false;
    }

    //Double and reinsert only real elements, which also clears out every BLANK
    private void resize() {
        Object[] old = table;
        table = new Object[old.length * 2];
        for (Object val : old) {
            if (val != null && val != BLANK) {
                int index = indexFor(val);
                while (table[index] != null) {
                    index = (index + 1) % table.length;
                }
                table[index] = val;
            }
        }
    }
}
