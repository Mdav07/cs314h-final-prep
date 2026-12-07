/**
 * TOPIC 5 (part 2): HASH TABLES, OPEN ADDRESSING      run:  ./test.sh ProbingHashSet
 * Lesson: lessons/05-hash-tables.md (read it first)
 *
 * A hash set where everything lives directly in the array. On a collision, step forward one slot
 * at a time (linear probing), wrapping around at the end: index = (index + 1) % table.length.
 *
 * The tricky part is removal. Say 3, 13 and 23 all want index 3, so they sit at 3, 4 and 5.
 * Remove 13 by setting slot 4 to null and contains(23) breaks: it starts at 3, sees 3, steps to 4,
 * sees null and gives up. So removal writes BLANK (a "tombstone") instead of null:
 *   - contains / remove: SKIP over BLANK and keep probing. Only null ends the search.
 *   - add: a BLANK slot can be reused, but first make sure val isn't already further along.
 *
 * LOAD_LIMIT is 0.5, lower than chaining's 0.75: probing slows down fast as clusters build up.
 * Compare objects with ==  BLANK (it's one specific object) and with .equals for elements.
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

    // ===================== YOUR CODE =====================

    /** 5g. Same as ChainingHashSet: |hashCode % table.length|, mod first. */
    int indexFor(Object val) {
        return 0; // TODO
    }

    /**
     * 5h. Start at indexFor(val) and probe forward until you hit null.
     * Skip BLANKs. Stop after table.length probes too, so you can't loop forever.
     */
    public boolean contains(Object val) {
        return false; // TODO
    }

    /**
     * 5i. If val is already present, return false. Otherwise put it in the first slot, starting from
     * indexFor(val), that is null OR BLANK. Then, if (double) size / table.length > LOAD_LIMIT, resize().
     */
    public boolean add(E val) {
        return false; // TODO
    }

    /** 5j. Find val like contains does. If found, overwrite its slot with BLANK (NOT null). */
    public boolean remove(Object val) {
        return false; // TODO
    }

    /** 5k. Double the table and re-insert every real element (skip nulls and BLANKs). */
    private void resize() {
        // TODO
    }
}
