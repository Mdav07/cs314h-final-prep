import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class TreeDrillsTest {

    //        8
    //      /   \
    //     3     10
    //    / \      \
    //   1   6      14
    //      / \    /
    //     4   7  13
    private static TreeDrills bst() {
        return new TreeDrills(8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13);
    }

    private static List<Integer> drain(Iterator<Integer> it) {
        List<Integer> out = new ArrayList<>();
        while (it.hasNext()) {
            out.add(it.next());
        }
        return out;
    }

    @Test
    void countOneChild() {
        assertEquals(2, new TreeDrills(1, 2, 3, null, 4, 5).countOneChild());
        assertEquals(0, new TreeDrills(1, 2, 3, 4, 5).countOneChild());
        assertEquals(0, new TreeDrills().countOneChild());
        assertEquals(3, new TreeDrills(1, null, 2, null, 3, null, 4).countOneChild());
        assertEquals(2, bst().countOneChild());
    }

    @Test
    void removeLeaves() {
        TreeDrills t = new TreeDrills(1, 2, 3, 4, 5);
        t.removeLeaves();
        assertEquals("1(2,-)", t.shape());
        t.removeLeaves();
        assertEquals("1", t.shape());
        t.removeLeaves();
        assertEquals("-", t.shape());
        t.removeLeaves();
        assertEquals("-", t.shape());
    }

    @Test
    void removeLeavesOnlyCurrentLeaves() {
        TreeDrills t = new TreeDrills(1, null, 2, null, 3, null, 4);
        t.removeLeaves();
        assertEquals("1(-,2(-,3))", t.shape(), "remove only the leaves that exist now, once");
        TreeDrills b = bst();
        b.removeLeaves();
        assertEquals("8(3(-,6),10(-,14))", b.shape());
    }

    @Test
    void trimMiddle() {
        TreeDrills t = bst();
        t.trim(5, 13);
        assertEquals("8(6(-,7),10(-,13))", t.shape());
    }

    @Test
    void trimRemovesTheRoot() {
        TreeDrills t = bst();
        t.trim(9, 20);
        assertEquals("10(-,14(13,-))", t.shape());
        TreeDrills u = bst();
        u.trim(2, 7);
        assertEquals("3(-,6(4,7))", u.shape());
    }

    @Test
    void trimEdgeCases() {
        TreeDrills all = bst();
        all.trim(0, 100);
        assertEquals(bst().shape(), all.shape());
        TreeDrills none = bst();
        none.trim(50, 60);
        assertEquals("-", none.shape());
        TreeDrills one = bst();
        one.trim(6, 6);
        assertEquals("6", one.shape());
    }

    @Test
    void equalsSameTrees() {
        assertTrue(bst().equals(bst()));
        assertTrue(new TreeDrills().equals(new TreeDrills()));
        TreeDrills t = bst();
        assertTrue(t.equals(t));
    }

    @Test
    void equalsDifferentTrees() {
        assertFalse(new TreeDrills(1, 2).equals(new TreeDrills(1, null, 2)), "same values, different shape");
        assertFalse(new TreeDrills(1, 2, 3).equals(new TreeDrills(1, 2, 4)), "same shape, different values");
        assertFalse(new TreeDrills(1, 2, 3).equals(new TreeDrills(1, 2)));
        assertFalse(new TreeDrills(1).equals(new TreeDrills()));
        assertFalse(new TreeDrills().equals(new TreeDrills(1)));
    }

    @Test
    void equalsOverridesObjectEquals() {
        TreeDrills t = bst();
        assertFalse(t.equals(null), "null must give false, not an exception");
        assertFalse(t.equals("8(3(1,6(4,7)),10(-,14(13,-)))"), "a different type must give false");
        Object asObject = bst();
        assertTrue(asObject.equals(t), "equals(Object) must be overridden, not overloaded");
        Set<TreeDrills> set = new HashSet<>();
        set.add(bst());
        assertTrue(set.contains(bst()), "HashSet uses equals(Object) and hashCode()");
        assertTrue(Arrays.asList(new TreeDrills(5), bst()).contains(bst()));
        assertEquals(bst().shape(), t.shape(), "equals must not change the tree");
    }

    @Test
    void lowestCommonAncestor() {
        TreeDrills t = bst();
        assertEquals(6, t.lowestCommonAncestor(4, 7));
        assertEquals(3, t.lowestCommonAncestor(1, 7));
        assertEquals(8, t.lowestCommonAncestor(4, 13));
        assertEquals(6, t.lowestCommonAncestor(6, 4));
        assertEquals(10, t.lowestCommonAncestor(13, 10));
        assertEquals(13, t.lowestCommonAncestor(13, 13));
        assertEquals(8, t.lowestCommonAncestor(8, 1));
    }

    @Test
    void fromSorted() {
        assertEquals("4(2(1,3),6(5,7))", TreeDrills.fromSorted(new int[] {1, 2, 3, 4, 5, 6, 7}).shape());
        assertEquals("2(1,3(-,4))", TreeDrills.fromSorted(new int[] {1, 2, 3, 4}).shape());
        assertEquals("5", TreeDrills.fromSorted(new int[] {5}).shape());
        assertEquals("-", TreeDrills.fromSorted(new int[0]).shape());
    }

    @Test
    void fromSortedLarger() {
        int[] values = new int[100];
        for (int i = 0; i < 100; i++) {
            values[i] = i * 3;
        }
        assertEquals(expectedShape(values, 0, values.length - 1), TreeDrills.fromSorted(values).shape());
    }

    // The answer key: the root of sorted[lo..hi] is the value at (lo + hi) / 2
    private static String expectedShape(int[] sorted, int lo, int hi) {
        if (lo > hi) {
            return "-";
        }
        int mid = (lo + hi) / 2;
        if (lo == hi) {
            return "" + sorted[mid];
        }
        return sorted[mid] + "(" + expectedShape(sorted, lo, mid - 1) + "," + expectedShape(sorted, mid + 1, hi) + ")";
    }

    @Test
    void rootToLeafPaths() {
        assertEquals(Arrays.asList("1 2 4", "1 2 5", "1 3"), new TreeDrills(1, 2, 3, 4, 5).rootToLeafPaths());
        assertEquals(Arrays.asList("8 3 1", "8 3 6 4", "8 3 6 7", "8 10 14 13"), bst().rootToLeafPaths());
        assertEquals(Collections.singletonList("7"), new TreeDrills(7).rootToLeafPaths());
        assertEquals(Collections.emptyList(), new TreeDrills().rootToLeafPaths());
    }

    @Test
    void isBalanced() {
        assertTrue(new TreeDrills().isBalanced());
        assertTrue(new TreeDrills(1).isBalanced());
        assertTrue(new TreeDrills(1, 2, 3, 4).isBalanced());
        assertTrue(new TreeDrills(1, 2).isBalanced());
        assertFalse(new TreeDrills(1, 2, null, 3).isBalanced(), "a chain of 3");
        assertFalse(new TreeDrills(1, 2, 3, 4, null, null, null, 8).isBalanced(), "node 2 has heights 1 and -1");
        assertFalse(bst().isBalanced(), "10 has heights -1 and 1");
    }

    @Test
    void isBalancedChecksEveryNodeNotJustTheRoot() {
        // root's subtrees both have height 2, but each of them is a lopsided chain
        TreeDrills t = new TreeDrills(1, 2, 3, 4, null, null, 5, 6, null, null, 7);
        assertFalse(t.isBalanced());
    }

    @Test
    void isMinHeap() {
        assertTrue(new TreeDrills().isMinHeap());
        assertTrue(new TreeDrills(1, 3, 2, 4, 5).isMinHeap());
        assertTrue(new TreeDrills(1, 1, 1, 1).isMinHeap(), "equal values are fine");
        assertTrue(new TreeDrills(3, 7, 4, 15, 10, 8, 21, 30, 17).isMinHeap(), "the lecture heap");
        assertFalse(new TreeDrills(1, 3, 2, null, 5).isMinHeap(), "not complete");
        assertFalse(new TreeDrills(1, 3, 4, 2, 5).isMinHeap(), "2 is under 3");
        assertFalse(new TreeDrills(1, null, 2).isMinHeap(), "a right child with no left child");
        assertFalse(new TreeDrills(1, 2, 3, 4, null, 6).isMinHeap(), "a gap in the last level");
        assertFalse(new TreeDrills(5, 7, 6, 8, 9, 6, 2).isMinHeap(), "the problem is deep on the right");
    }

    @Test
    void iteratorInOrder() {
        assertEquals(Arrays.asList(1, 3, 4, 6, 7, 8, 10, 13, 14), drain(bst().iterator()));
        assertEquals(Arrays.asList(4, 2, 5, 1, 3), drain(new TreeDrills(1, 2, 3, 4, 5).iterator()));
        assertEquals(Arrays.asList(1, 2, 3), drain(new TreeDrills(1, null, 2, null, 3).iterator()));
        assertEquals(Arrays.asList(3, 2, 1), drain(new TreeDrills(1, 2, null, 3).iterator()));
    }

    @Test
    void iteratorEmptyAndEnd() {
        Iterator<Integer> empty = new TreeDrills().iterator();
        assertFalse(empty.hasNext());
        assertThrows(NoSuchElementException.class, empty::next);
        Iterator<Integer> it = new TreeDrills(5).iterator();
        assertTrue(it.hasNext());
        assertTrue(it.hasNext(), "hasNext must not move the iterator");
        assertEquals(5, (int) it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorsAreIndependentAndForEachWorks() {
        TreeDrills t = bst();
        Iterator<Integer> a = t.iterator();
        Iterator<Integer> b = t.iterator();
        assertEquals(1, (int) a.next());
        assertEquals(3, (int) a.next());
        assertEquals(1, (int) b.next());
        int sum = 0;
        for (int v : t) {
            sum += v;
        }
        assertEquals(66, sum);
        assertEquals(bst().shape(), t.shape(), "iterating must not change the tree");
    }

    @Test
    void hashCodeMatchesEquals() {
        assertEquals(bst().hashCode(), bst().hashCode());
        assertNotEquals(bst(), new TreeDrills(8));
    }
}
