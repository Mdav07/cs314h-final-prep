import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

public class AVLTreeTest {

    private static AVLTree build(int... values) {
        AVLTree t = new AVLTree();
        for (int v : values) {
            t.add(v);
        }
        return t;
    }

    private static AVLTree.Node leaf(int v) {
        return new AVLTree.Node(v);
    }

    private static AVLTree.Node node(int v, AVLTree.Node left, AVLTree.Node right) {
        AVLTree.Node n = new AVLTree.Node(v);
        n.left = left;
        n.right = right;
        n.height = 1 + Math.max(AVLTree.height(left), AVLTree.height(right));
        return n;
    }

    @Test
    void updateHeight() {
        AVLTree.Node n = new AVLTree.Node(5);
        n.left = node(3, leaf(1), null);
        AVLTree.updateHeight(n);
        assertEquals(2, n.height);
        n.left = null;
        AVLTree.updateHeight(n);
        assertEquals(0, n.height);
    }

    @Test
    void rotateRight() {
        // 5(3(1,4),6) -> 3(1,5(4,6))
        AVLTree.Node root = node(5, node(3, leaf(1), leaf(4)), leaf(6));
        AVLTree.Node result = AVLTree.rotateRight(root);
        assertEquals("3(1,5(4,6))", AVLTree.shape(result));
        assertEquals(2, result.height);
        assertEquals(1, result.right.height);
    }

    @Test
    void rotateLeft() {
        // 2(1,4(3,5)) -> 4(2(1,3),5)
        AVLTree.Node root = node(2, leaf(1), node(4, leaf(3), leaf(5)));
        AVLTree.Node result = AVLTree.rotateLeft(root);
        assertEquals("4(2(1,3),5)", AVLTree.shape(result));
        assertEquals(2, result.height);
        assertEquals(1, result.left.height);
    }

    @Test
    void rebalanceLeavesBalancedNodesAlone() {
        AVLTree.Node root = node(2, leaf(1), null);
        assertEquals("2(1,-)", AVLTree.shape(AVLTree.rebalance(root)));
    }

    @Test
    void fourCases() {
        assertEquals("2(1,3)", build(3, 2, 1).shape(), "LL: one right rotation");
        assertEquals("2(1,3)", build(1, 2, 3).shape(), "RR: one left rotation");
        assertEquals("2(1,3)", build(3, 1, 2).shape(), "LR: left rotation on the child, then right rotation");
        assertEquals("2(1,3)", build(1, 3, 2).shape(), "RL: right rotation on the child, then left rotation");
    }

    @Test
    void sortedInputStaysBalanced() {
        AVLTree t = build(1, 2, 3, 4, 5, 6, 7);
        assertEquals("4(2(1,3),6(5,7))", t.shape());
        assertEquals(2, t.height());
        assertNull(t.checkAVL());
    }

    @Test
    void rotationDeeperInTheTree() {
        AVLTree t = build(50, 30, 70, 20, 40, 10);
        // 10 makes 50 left-heavy by 2 with 30 leaning left: rotate right at the root
        assertEquals("30(20(10,-),50(40,70))", t.shape());
        assertNull(t.checkAVL());
    }

    @Test
    void doubleRotationDeeperInTheTree() {
        AVLTree t = build(50, 30, 70, 20, 40, 45);
        // 45 goes under 40: 50 is left-heavy by 2 but 30 leans RIGHT: LR case
        assertEquals("40(30(20,-),50(45,70))", t.shape());
        assertNull(t.checkAVL());
    }

    @Test
    void addReturnsAndSize() {
        AVLTree t = new AVLTree();
        assertTrue(t.add(5));
        assertTrue(t.add(3));
        assertFalse(t.add(5));
        assertEquals(2, t.size());
    }

    @Test
    void thousandSortedValues() {
        AVLTree t = new AVLTree();
        for (int i = 1; i <= 1000; i++) {
            t.add(i);
        }
        assertNull(t.checkAVL());
        assertEquals(1000, t.size());
        assertTrue(t.height() <= 14, "height " + t.height() + " is too tall (a plain BST would be 999)");
    }

    @Test
    void randomValuesStayValid() {
        Random rand = new Random(314);
        AVLTree t = new AVLTree();
        for (int i = 0; i < 2000; i++) {
            t.add(rand.nextInt(5000));
            if (i % 100 == 0) {
                assertNull(t.checkAVL());
            }
        }
        assertNull(t.checkAVL());
    }
}
