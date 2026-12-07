import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

import org.junit.jupiter.api.Test;

public class MinHeapTest {

    private static MinHeap<Integer> build(int... values) {
        MinHeap<Integer> h = new MinHeap<>();
        for (int v : values) {
            h.add(v);
        }
        return h;
    }

    private static void assertValidHeap(MinHeap<Integer> h) {
        for (int i = 2; i <= h.size(); i++) {
            int parent = (Integer) h.slot(i / 2);
            int child = (Integer) h.slot(i);
            assertTrue(parent <= child,
                    "parent " + parent + " at index " + (i / 2) + " is bigger than child " + child + " at " + i);
        }
    }

    @Test
    void peek() {
        assertThrows(NoSuchElementException.class, () -> new MinHeap<Integer>().peek());
        MinHeap<Integer> h = build(5, 2, 8);
        assertEquals(2, h.peek());
        assertEquals(3, h.size(), "peek must not remove");
    }

    @Test
    void addMatchesLecture() {
        MinHeap<Integer> h = build(3, 7, 4, 15, 10, 8, 21, 30, 17);
        assertEquals("[3, 7, 4, 15, 10, 8, 21, 30, 17]", h.toString());
        h.add(12);
        assertEquals("[3, 7, 4, 15, 10, 8, 21, 30, 17, 12]", h.toString());
        h.add(5);
        assertEquals("[3, 5, 4, 15, 7, 8, 21, 30, 17, 12, 10]", h.toString());
        assertEquals(11, h.size());
    }

    @Test
    void addNewMinimumGoesToRoot() {
        MinHeap<Integer> h = build(3, 5, 4);
        h.add(1);
        assertEquals("[1, 3, 4, 5]", h.toString());
    }

    @Test
    void addResizesAndKeepsIndexZeroUnused() {
        MinHeap<Integer> h = new MinHeap<>();
        int startLength = h.arrayLength();
        for (int i = 20; i >= 1; i--) {
            h.add(i);
        }
        assertEquals(20, h.size());
        assertTrue(h.arrayLength() > startLength, "array should have grown");
        assertNull(h.slot(0), "index 0 stays unused");
        assertEquals(1, h.peek());
        assertValidHeap(h);
    }

    @Test
    void removeMatchesLecture() {
        MinHeap<Integer> h = build(3, 7, 4, 15, 10, 8, 21, 30, 17, 12, 5);
        assertEquals(3, h.remove());
        assertEquals("[4, 5, 8, 15, 7, 10, 21, 30, 17, 12]", h.toString());
        assertEquals(10, h.size());
        assertNull(h.slot(11), "the old last slot should be cleared");
    }

    @Test
    void removeWhenOnlyLeftChildExists() {
        MinHeap<Integer> h = build(1, 2, 3, 4);
        assertEquals(1, h.remove());
        assertEquals("[2, 4, 3]", h.toString());
        assertEquals(2, h.remove());
        assertEquals("[3, 4]", h.toString());
    }

    @Test
    void removeEmptyThrows() {
        assertThrows(NoSuchElementException.class, () -> new MinHeap<Integer>().remove());
        MinHeap<Integer> h = build(4);
        assertEquals(4, h.remove());
        assertTrue(h.isEmpty());
        assertThrows(NoSuchElementException.class, h::remove);
    }

    @Test
    void removeAllGivesSortedOrderWithDuplicates() {
        Random rand = new Random(314);
        MinHeap<Integer> h = new MinHeap<>();
        List<Integer> expected = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            int v = rand.nextInt(50);
            h.add(v);
            expected.add(v);
            assertValidHeap(h);
        }
        Collections.sort(expected);
        List<Integer> actual = new ArrayList<>();
        while (!h.isEmpty()) {
            actual.add(h.remove());
            assertValidHeap(h);
        }
        assertEquals(expected, actual);
    }

    @Test
    void worksWithStrings() {
        MinHeap<String> h = new MinHeap<>();
        h.add("pear");
        h.add("apple");
        h.add("fig");
        assertEquals("apple", h.remove());
        assertEquals("fig", h.remove());
        assertEquals("pear", h.remove());
    }

    @Test
    void heapify() {
        MinHeap<Integer> h = MinHeap.heapify(new Integer[] {9, 8, 7, 6, 5, 4, 3, 2, 1});
        assertEquals(9, h.size());
        assertEquals("[1, 2, 3, 6, 5, 4, 7, 8, 9]", h.toString());
        h.add(0);
        assertEquals(0, h.remove());
        for (int i = 1; i <= 9; i++) {
            assertEquals(i, h.remove());
        }
        MinHeap<Integer> empty = MinHeap.heapify(new Integer[0]);
        assertTrue(empty.isEmpty());
        empty.add(3);
        assertEquals(3, empty.peek());
    }
}
