import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

public class IntTreeTest {

    //      1
    //     / \
    //    2   3
    //   / \
    //  4   5
    private static IntTree sample() {
        return new IntTree(1, 2, 3, 4, 5);
    }

    @Test
    void traversals() {
        IntTree t = sample();
        assertEquals(Arrays.asList(1, 2, 4, 5, 3), t.preOrder());
        assertEquals(Arrays.asList(4, 2, 5, 1, 3), t.inOrder());
        assertEquals(Arrays.asList(4, 5, 2, 3, 1), t.postOrder());
    }

    @Test
    void traversalsLopsided() {
        IntTree t = new IntTree(1, null, 2, 3);
        assertEquals("1(-,2(3,-))", t.shape());
        assertEquals(Arrays.asList(1, 2, 3), t.preOrder());
        assertEquals(Arrays.asList(1, 3, 2), t.inOrder());
        assertEquals(Arrays.asList(3, 2, 1), t.postOrder());
    }

    @Test
    void traversalsEmpty() {
        IntTree t = new IntTree();
        assertEquals(Collections.emptyList(), t.preOrder());
        assertEquals(Collections.emptyList(), t.inOrder());
        assertEquals(Collections.emptyList(), t.postOrder());
        assertEquals(Collections.emptyList(), t.levelOrder());
    }

    @Test
    void levelOrder() {
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), sample().levelOrder());
        assertEquals(Arrays.asList(8, 3, 10, 1, 6, 14, 4, 7, 13),
                new IntTree(8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13).levelOrder());
    }

    @Test
    void height() {
        assertEquals(-1, new IntTree().height());
        assertEquals(0, new IntTree(7).height());
        assertEquals(2, sample().height());
        assertEquals(3, new IntTree(1, null, 2, null, 3, null, 4).height());
    }

    @Test
    void countLeaves() {
        assertEquals(0, new IntTree().countLeaves());
        assertEquals(1, new IntTree(7).countLeaves());
        assertEquals(3, sample().countLeaves());
        assertEquals(1, new IntTree(1, null, 2, null, 3).countLeaves());
    }

    @Test
    void isFull() {
        assertTrue(new IntTree().isFull());
        assertTrue(new IntTree(1).isFull());
        assertTrue(sample().isFull());
        assertFalse(new IntTree(1, 2).isFull());
        assertFalse(new IntTree(1, 2, 3, 4).isFull());
    }

    @Test
    void isComplete() {
        assertTrue(new IntTree().isComplete());
        assertTrue(new IntTree(1).isComplete());
        assertTrue(new IntTree(1, 2).isComplete());
        assertTrue(new IntTree(1, 2, 3, 4).isComplete());
        assertTrue(sample().isComplete());
        assertFalse(new IntTree(1, null, 2).isComplete());
        assertFalse(new IntTree(1, 2, 3, null, 4).isComplete());
        assertFalse(new IntTree(1, 2, 3, 4, null, 5).isComplete());
        assertFalse(new IntTree(1, 2, null, 3).isComplete());
    }

    @Test
    void sumAtDepth() {
        IntTree t = sample();
        assertEquals(1, t.sumAtDepth(0));
        assertEquals(5, t.sumAtDepth(1));
        assertEquals(9, t.sumAtDepth(2));
        assertEquals(0, t.sumAtDepth(3));
    }

    @Test
    void hasPathSum() {
        IntTree t = sample();
        assertTrue(t.hasPathSum(7));
        assertTrue(t.hasPathSum(8));
        assertTrue(t.hasPathSum(4));
        assertFalse(t.hasPathSum(3), "1+2 stops at 2, which is not a leaf");
        assertFalse(t.hasPathSum(1), "the root alone is not a leaf here");
        assertFalse(new IntTree().hasPathSum(0));
        assertTrue(new IntTree(-2, null, -3).hasPathSum(-5));
    }

    @Test
    void mirror() {
        IntTree t = sample();
        t.mirror();
        assertEquals("1(3,2(5,4))", t.shape());
        IntTree lop = new IntTree(1, null, 2, 3);
        lop.mirror();
        assertEquals("1(2(-,3),-)", lop.shape());
        IntTree empty = new IntTree();
        empty.mirror();
        assertEquals("-", empty.shape());
    }

    @Test
    void isValidBST() {
        assertTrue(new IntTree().isValidBST());
        assertTrue(new IntTree(8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13).isValidBST());
        assertFalse(new IntTree(5, 3, 8, null, 6).isValidBST(), "6 is in 5's left subtree");
        assertFalse(new IntTree(5, 3, 8, null, null, 4, 9).isValidBST(), "4 is in 5's right subtree");
        assertFalse(new IntTree(5, 5).isValidBST(), "no duplicates in a BST");
        assertFalse(new IntTree(5, 7, 3).isValidBST());
    }

    @Test
    void fromPreAndInOrder() {
        IntTree t = IntTree.fromPreAndInOrder(new int[] {1, 2, 4, 5, 3}, new int[] {4, 2, 5, 1, 3});
        assertEquals("1(2(4,5),3)", t.shape());
        // the question from discussion 11/13 with letters A..F written as 1..6
        IntTree d = IntTree.fromPreAndInOrder(new int[] {1, 2, 4, 5, 3, 6}, new int[] {4, 2, 5, 1, 3, 6});
        assertEquals("1(2(4,5),3(-,6))", d.shape());
        IntTree empty = IntTree.fromPreAndInOrder(new int[0], new int[0]);
        assertEquals("-", empty.shape());
    }
}
