import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class ProbingHashSetTest {

    @Test
    void indexFor() {
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        assertEquals(3, s.indexFor(13));
        assertEquals(7, s.indexFor(-7));
        int minIndex = s.indexFor(Integer.MIN_VALUE);
        assertTrue(minIndex >= 0 && minIndex < 10, "Integer.MIN_VALUE gave index " + minIndex);
    }

    @Test
    void linearProbing() {
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        assertTrue(s.add(3));
        assertTrue(s.add(13));
        assertTrue(s.add(23));
        assertEquals(3, s.table[3]);
        assertEquals(13, s.table[4], "13 collides at 3, so it moves to 4");
        assertEquals(23, s.table[5], "23 collides at 3 and 4, so it moves to 5");
        assertFalse(s.add(13));
        assertEquals(3, s.size());
    }

    @Test
    void probingWrapsAround() {
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        s.add(9);
        s.add(19);
        assertEquals(9, s.table[9]);
        assertEquals(19, s.table[0], "past the end wraps to index 0");
        assertTrue(s.contains(19));
    }

    @Test
    void containsSkipsGaps() {
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        s.add(3);
        s.add(13);
        assertTrue(s.contains(13));
        assertFalse(s.contains(23));
        assertFalse(s.contains(4));
    }

    @Test
    void removeLeavesBlank() {
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        s.add(3);
        s.add(13);
        s.add(23);
        assertTrue(s.remove(13));
        assertSame(ProbingHashSet.BLANK, s.table[4], "removed slots become BLANK, not null");
        assertEquals(2, s.size());
        assertTrue(s.contains(23), "23 is past the BLANK: contains has to keep going");
        assertFalse(s.contains(13));
        assertFalse(s.remove(13));
        assertTrue(s.remove(23), "remove has to skip the BLANK too");
        assertEquals(1, s.size());
    }

    @Test
    void addReusesBlankButChecksForDuplicatesFirst() {
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        s.add(3);
        s.add(13);
        s.add(23);
        s.remove(13);
        assertFalse(s.add(23), "23 is already in the table, past the BLANK");
        assertEquals(2, s.size());
        assertTrue(s.add(33));
        assertEquals(33, s.table[4], "33 reuses the BLANK slot at 4");
        assertNull(s.table[6]);
    }

    @Test
    void resizeAboveHalfFull() {
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        for (int i = 0; i < 5; i++) {
            s.add(i * 10);
        }
        assertEquals(10, s.capacity(), "5 / 10 = 0.5 is not above the limit");
        s.add(7);
        assertEquals(20, s.capacity());
        for (int i = 0; i < 5; i++) {
            assertTrue(s.contains(i * 10), "lost " + (i * 10));
        }
        assertTrue(s.contains(7));
        assertEquals(10, s.table[10], "after resizing to 20, 10 belongs at index 10");
    }

    @Test
    void resizeDropsBlanks() {
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        s.add(1);
        s.add(2);
        s.remove(2);
        for (int i = 3; i <= 7; i++) {
            s.add(i);
        }
        assertEquals(20, s.capacity());
        for (Object slot : s.table) {
            assertTrue(slot != ProbingHashSet.BLANK, "resize should not copy BLANKs");
        }
    }

    @Test
    void manyRandomOperations() {
        Random rand = new Random(314);
        ProbingHashSet<Integer> s = new ProbingHashSet<>();
        Set<Integer> expected = new HashSet<>();
        for (int i = 0; i < 5000; i++) {
            int v = rand.nextInt(400) - 200;
            if (rand.nextInt(3) > 0) {
                assertEquals(expected.add(v), s.add(v), "add(" + v + ")");
            } else {
                assertEquals(expected.remove(v), s.remove(v), "remove(" + v + ")");
            }
            assertEquals(expected.size(), s.size());
        }
        for (int v = -200; v < 200; v++) {
            assertEquals(expected.contains(v), s.contains(v), "contains(" + v + ")");
        }
    }

    @Test
    void worksWithStrings() {
        ProbingHashSet<String> s = new ProbingHashSet<>();
        assertTrue(s.add("hash"));
        assertTrue(s.add("table"));
        assertTrue(s.contains("ha" + "sh"));
        assertTrue(s.remove("hash"));
        assertFalse(s.contains("hash"));
        assertTrue(s.contains("table"));
    }
}
