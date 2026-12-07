import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

public class IntListTest {

    private static void check(IntList list, Integer... expected) {
        assertEquals(Arrays.asList(expected), list.toList(), "list contents");
        assertNull(list.checkInvariants(), "first/last/size out of sync");
    }

    private static Object[] nodes(IntList list) {
        Object[] result = new Object[list.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = list.nodeAt(i);
        }
        return result;
    }

    // ---------- removeAll ----------

    @Test
    void removeAllMiddleAndEnds() {
        IntList list = new IntList(3, 1, 3, 2, 3);
        Object one = list.nodeAt(1);
        Object two = list.nodeAt(3);
        list.removeAll(3);
        check(list, 1, 2);
        assertSame(one, list.nodeAt(0), "should reuse the existing nodes");
        assertSame(two, list.nodeAt(1), "should reuse the existing nodes");
    }

    @Test
    void removeAllEverything() {
        IntList list = new IntList(3, 3, 3);
        list.removeAll(3);
        check(list);
    }

    @Test
    void removeAllNothingMatches() {
        IntList list = new IntList(1, 2);
        list.removeAll(9);
        check(list, 1, 2);
    }

    @Test
    void removeAllLastNodeUpdatesLast() {
        IntList list = new IntList(1, 2, 5, 5);
        list.removeAll(5);
        check(list, 1, 2);
    }

    @Test
    void removeAllEmpty() {
        IntList list = new IntList();
        list.removeAll(1);
        check(list);
    }

    // ---------- reverse ----------

    @Test
    void reverseFour() {
        IntList list = new IntList(1, 2, 3, 4);
        Object[] before = nodes(list);
        list.reverse();
        check(list, 4, 3, 2, 1);
        for (int i = 0; i < before.length; i++) {
            assertSame(before[before.length - 1 - i], list.nodeAt(i), "reverse must not create nodes");
        }
    }

    @Test
    void reverseSmall() {
        IntList empty = new IntList();
        empty.reverse();
        check(empty);
        IntList one = new IntList(7);
        one.reverse();
        check(one, 7);
    }

    // ---------- insertSorted ----------

    @Test
    void insertSortedMiddle() {
        IntList list = new IntList(1, 3, 5);
        list.insertSorted(4);
        check(list, 1, 3, 4, 5);
    }

    @Test
    void insertSortedFront() {
        IntList list = new IntList(1, 3, 5);
        list.insertSorted(0);
        check(list, 0, 1, 3, 5);
    }

    @Test
    void insertSortedBack() {
        IntList list = new IntList(1, 3, 5);
        list.insertSorted(9);
        check(list, 1, 3, 5, 9);
    }

    @Test
    void insertSortedEmptyAndDuplicates() {
        IntList list = new IntList();
        list.insertSorted(7);
        check(list, 7);
        list.insertSorted(7);
        list.insertSorted(2);
        list.insertSorted(7);
        check(list, 2, 7, 7, 7);
    }

    // ---------- stutter ----------

    @Test
    void stutterThree() {
        IntList list = new IntList(1, 2, 3);
        list.stutter();
        check(list, 1, 1, 2, 2, 3, 3);
    }

    @Test
    void stutterEmptyAndOne() {
        IntList empty = new IntList();
        empty.stutter();
        check(empty);
        IntList one = new IntList(5);
        one.stutter();
        check(one, 5, 5);
    }

    // ---------- interleave ----------

    @Test
    void interleaveOtherLonger() {
        IntList a = new IntList(1, 2, 3);
        IntList b = new IntList(10, 20, 30, 40, 50);
        Object fifty = b.nodeAt(4);
        a.interleave(b);
        check(a, 1, 10, 2, 20, 3, 30, 40, 50);
        check(b);
        assertSame(fifty, a.nodeAt(7), "should reuse other's nodes");
    }

    @Test
    void interleaveThisLonger() {
        IntList a = new IntList(1, 2, 3, 4);
        IntList b = new IntList(10);
        a.interleave(b);
        check(a, 1, 10, 2, 3, 4);
        check(b);
    }

    @Test
    void interleaveSameLength() {
        IntList a = new IntList(1, 2);
        IntList b = new IntList(10, 20);
        a.interleave(b);
        check(a, 1, 10, 2, 20);
        check(b);
    }

    @Test
    void interleaveEmpties() {
        IntList a = new IntList();
        IntList b = new IntList(4, 5);
        a.interleave(b);
        check(a, 4, 5);
        check(b);

        IntList c = new IntList(1, 2);
        c.interleave(new IntList());
        check(c, 1, 2);
    }

    @Test
    void reusedListStillWorks() {
        IntList a = new IntList(1, 2);
        IntList b = new IntList(3, 4, 5);
        a.interleave(b);
        a.removeAll(5);
        a.reverse();
        a.stutter();
        check(a, 4, 4, 2, 2, 3, 3, 1, 1);
        List<Integer> unused = b.toList();
        assertEquals(0, unused.size());
    }
}
