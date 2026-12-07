import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class ChainingHashSetTest {

    @Test
    void indexFor() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        assertEquals(3, s.indexFor(13));
        assertEquals(7, s.indexFor(-7));
        assertEquals(0, s.indexFor(20));
        int minIndex = s.indexFor(Integer.MIN_VALUE);
        assertTrue(minIndex >= 0 && minIndex < 10, "Integer.MIN_VALUE gave index " + minIndex);
    }

    @Test
    void addPutsCollisionsInTheSameBucket() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        assertTrue(s.add(3));
        assertTrue(s.add(13));
        assertTrue(s.add(-23));
        assertTrue(s.add(5));
        assertEquals(4, s.size());
        assertEquals(3, s.con[3].size(), "3, 13 and -23 all hash to index 3");
        assertEquals(1, s.con[5].size());
        assertNull(s.con[0], "untouched buckets stay null");
    }

    @Test
    void noDuplicates() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        assertTrue(s.add(3));
        assertFalse(s.add(3));
        assertEquals(1, s.size());
        assertEquals(1, s.con[3].size());
    }

    @Test
    void contains() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        s.add(3);
        s.add(13);
        assertTrue(s.contains(3));
        assertTrue(s.contains(13));
        assertFalse(s.contains(23));
        assertFalse(s.contains(4));
        assertFalse(new ChainingHashSet<String>().contains("x"));
    }

    @Test
    void removeNullsEmptyBuckets() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        s.add(3);
        s.add(13);
        assertFalse(s.remove(23));
        assertTrue(s.remove(3));
        assertEquals(1, s.size());
        assertFalse(s.contains(3));
        assertTrue(s.contains(13));
        assertTrue(s.remove(13));
        assertNull(s.con[3], "an emptied bucket goes back to null");
        assertEquals(0, s.size());
        assertFalse(s.remove(13));
    }

    @Test
    void resizeAtLoadLimit() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        for (int i = 0; i < 7; i++) {
            s.add(i);
        }
        assertEquals(10, s.capacity(), "7 / 10 = 0.7 is not above 0.75 yet");
        s.add(7);
        assertEquals(20, s.capacity(), "8 / 10 = 0.8 is above 0.75, so double");
        assertEquals(8, s.size());
    }

    @Test
    void resizeRehashes() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        int[] values = {13, 3, 23, 1, 2, 4, 5, 6};
        for (int v : values) {
            s.add(v);
        }
        assertEquals(20, s.capacity());
        assertTrue(s.con[13] != null && s.con[13].contains(13), "after resizing to 20, 13 belongs at index 13");
        assertEquals(2, s.con[3].size(), "3 and 23 both belong at index 3 when the length is 20");
        for (int v : values) {
            assertTrue(s.contains(v), "lost " + v + " during resize");
        }
    }

    @Test
    void manyRandomOperations() {
        Random rand = new Random(314);
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        Set<Integer> expected = new HashSet<>();
        for (int i = 0; i < 5000; i++) {
            int v = rand.nextInt(2000) - 1000;
            if (rand.nextBoolean()) {
                assertEquals(expected.add(v), s.add(v), "add(" + v + ")");
            } else {
                assertEquals(expected.remove(v), s.remove(v), "remove(" + v + ")");
            }
            assertEquals(expected.size(), s.size());
            assertTrue((double) s.size() / s.capacity() <= ChainingHashSet.LOAD_LIMIT, "load factor too high");
        }
        for (int v = -1000; v < 1000; v++) {
            assertEquals(expected.contains(v), s.contains(v), "contains(" + v + ")");
        }
    }

    @Test
    void iteratorVisitsEverythingOnce() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        Set<Integer> expected = new HashSet<>();
        for (int v : new int[] {8, 14, 19, 0, 33, -4}) {
            s.add(v);
            expected.add(v);
        }
        Set<Integer> seen = new HashSet<>();
        int count = 0;
        for (int v : s) {
            seen.add(v);
            count++;
        }
        assertEquals(expected, seen);
        assertEquals(6, count);
    }

    @Test
    void iteratorEmpty() {
        assertFalse(new ChainingHashSet<Integer>().iterator().hasNext());
    }

    @Test
    void iteratorMatchesExamExample() {
        // size 3, con = [null, [8], null, [14, 19], null, ...] once 8, 14 and 19 sit in a length-5 table.
        // Here the length is 10, so 8 -> 8, 14 -> 4, 19 -> 9: three separate buckets.
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        s.add(8);
        s.add(14);
        s.add(19);
        Iterator<Integer> it = s.iterator();
        assertEquals(14, it.next(), "buckets are visited in index order");
        assertTrue(it.hasNext());
        assertTrue(it.hasNext(), "hasNext must not change anything");
        it.remove();
        assertNull(s.con[4], "removing 14 empties bucket 4");
        assertEquals(2, s.size());
        assertTrue(it.hasNext());
        assertEquals(8, it.next());
        assertEquals(19, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorRemoveEvens() {
        ChainingHashSet<Integer> s = new ChainingHashSet<>();
        for (int i = 0; i < 40; i++) {
            s.add(i);
        }
        Iterator<Integer> it = s.iterator();
        int visited = 0;
        while (it.hasNext()) {
            int v = it.next();
            visited++;
            if (v % 2 == 0) {
                it.remove();
            }
        }
        assertEquals(40, visited);
        assertEquals(20, s.size());
        for (int i = 0; i < 40; i++) {
            assertEquals(i % 2 == 1, s.contains(i), "contains(" + i + ")");
        }
        for (int i = 0; i < s.capacity(); i++) {
            assertTrue(s.con[i] == null || !s.con[i].isEmpty(), "bucket " + i + " is empty but not null");
        }
    }
}
