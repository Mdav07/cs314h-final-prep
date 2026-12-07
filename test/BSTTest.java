import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

public class BSTTest {

    @SafeVarargs
    private static <E extends Comparable<? super E>> BST<E> build(E... values) {
        BST<E> t = new BST<>();
        for (E v : values) {
            t.add(v);
        }
        return t;
    }

    //      50
    //    /    \
    //   30     70
    //  /  \   /  \
    // 20  40 60  80
    //    /  \
    //   35  45
    private static BST<Integer> sample() {
        return build(50, 30, 70, 20, 40, 60, 80, 35, 45);
    }

    @Test
    void addShapeAndSize() {
        BST<Integer> t = new BST<>();
        assertTrue(t.add(50));
        assertTrue(t.add(30));
        assertTrue(t.add(70));
        assertTrue(t.add(40));
        assertFalse(t.add(30), "duplicates are not added");
        assertEquals("50(30(-,40),70)", t.shape());
        assertEquals(4, t.size());
        assertEquals("50(30(20,40(35,45)),70(60,80))", sample().shape());
    }

    @Test
    void addWorksWithStrings() {
        BST<String> t = build("m", "c", "x", "a");
        assertEquals("m(c(a,-),x)", t.shape());
    }

    @Test
    void contains() {
        BST<Integer> t = sample();
        for (int v : new int[] {50, 30, 70, 20, 40, 60, 80, 35, 45}) {
            assertTrue(t.contains(v), "should contain " + v);
        }
        for (int v : new int[] {0, 25, 36, 55, 100}) {
            assertFalse(t.contains(v), "should not contain " + v);
        }
        assertFalse(new BST<Integer>().contains(1));
    }

    @Test
    void minMax() {
        assertEquals(20, sample().min());
        assertEquals(80, sample().max());
        assertNull(new BST<Integer>().min());
        assertNull(new BST<Integer>().max());
        assertEquals(5, build(5).min());
    }

    @Test
    void removeNotFound() {
        BST<Integer> t = sample();
        assertFalse(t.remove(36));
        assertEquals(9, t.size());
        assertEquals("50(30(20,40(35,45)),70(60,80))", t.shape());
    }

    @Test
    void removeLeaf() {
        BST<Integer> t = sample();
        assertTrue(t.remove(35));
        assertEquals("50(30(20,40(-,45)),70(60,80))", t.shape());
        assertEquals(8, t.size());
    }

    @Test
    void removeOneChild() {
        BST<Integer> t = sample();
        t.remove(35);
        assertTrue(t.remove(40));
        assertEquals("50(30(20,45),70(60,80))", t.shape());
        assertEquals(7, t.size());
    }

    @Test
    void removeTwoChildrenUsesPredecessor() {
        BST<Integer> t = sample();
        assertTrue(t.remove(30));
        assertEquals("50(20(-,40(35,45)),70(60,80))", t.shape());
        assertEquals(8, t.size());
    }

    @Test
    void removeRoot() {
        BST<Integer> t = sample();
        assertTrue(t.remove(50));
        assertEquals("45(30(20,40(35,-)),70(60,80))", t.shape());
        BST<Integer> one = build(1);
        assertTrue(one.remove(1));
        assertEquals("-", one.shape());
        assertEquals(0, one.size());
    }

    @Test
    void removeEverythingRandomly() {
        Random rand = new Random(314);
        BST<Integer> t = new BST<>();
        TreeSet<Integer> expected = new TreeSet<>();
        for (int i = 0; i < 300; i++) {
            int v = rand.nextInt(200);
            assertEquals(expected.add(v), t.add(v));
        }
        for (int i = 0; i < 400; i++) {
            int v = rand.nextInt(200);
            assertEquals(expected.remove(v), t.remove(v), "remove(" + v + ")");
            assertEquals(expected.size(), t.size());
        }
        assertEquals(new ArrayList<>(expected), t.inOrder());
    }

    @Test
    void height() {
        assertEquals(-1, new BST<Integer>().height());
        assertEquals(0, build(1).height());
        assertEquals(3, sample().height());
        assertEquals(4, build(1, 2, 3, 4, 5).height(), "sorted input makes a linked list");
    }

    @Test
    void inOrder() {
        assertEquals(Arrays.asList(20, 30, 35, 40, 45, 50, 60, 70, 80), sample().inOrder());
        assertEquals(Collections.emptyList(), new BST<Integer>().inOrder());
    }

    @Test
    void countInRange() {
        BST<Integer> t = sample();
        assertEquals(4, t.countInRange(33, 52));
        assertEquals(9, t.countInRange(0, 100));
        assertEquals(1, t.countInRange(45, 45));
        assertEquals(0, t.countInRange(81, 90));
        assertEquals(0, new BST<Integer>().countInRange(0, 10));
    }

    @Test
    void kthSmallest() {
        BST<Integer> t = sample();
        List<Integer> sorted = Arrays.asList(20, 30, 35, 40, 45, 50, 60, 70, 80);
        for (int k = 1; k <= sorted.size(); k++) {
            assertEquals(sorted.get(k - 1), t.kthSmallest(k), "k = " + k);
        }
        assertThrows(IllegalArgumentException.class, () -> t.kthSmallest(0));
        assertThrows(IllegalArgumentException.class, () -> t.kthSmallest(10));
    }
}
