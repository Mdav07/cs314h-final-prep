import java.util.ArrayList;
import java.util.List;

/**
 * TOPIC 3: BINARY SEARCH TREES     run:  ./test.sh BST
 * Lesson: lessons/03-bst.md (read it first)
 *
 * A binary search tree with no duplicates (a set), like TreeSet.
 * For every node: everything in its left subtree is smaller, everything in its right subtree is larger.
 * Compare with compareTo, never with < or ==.
 *
 * THE pattern for methods that change the tree's shape ("x = change(x)"):
 *     root = add(root, val);                  // public method
 *     private Node<E> add(Node<E> n, E val) {
 *         if (n == null) return new Node<>(val);   // fell off the tree: this is the spot
 *         if (smaller) n.left = add(n.left, val);  // reattach whatever comes back
 *         ...
 *         return n;                                // hand this subtree back to my parent
 *     }
 * You never need a "parent" pointer with this pattern. Keep size correct.
 */
public class BST<E extends Comparable<? super E>> {
    private Node<E> root;
    private int size;

    private static class Node<E> {
        private E data;
        private Node<E> left;
        private Node<E> right;

        private Node(E data) {
            this.data = data;
        }
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public int size() {
        return size;
    }

    // Shape of the tree as text: "50(30(-,40),70)" means 30 has only a right child, 40.
    public String shape() {
        return shape(root);
    }

    private static <E> String shape(Node<E> n) {
        if (n == null) {
            return "-";
        }
        if (n.left == null && n.right == null) {
            return "" + n.data;
        }
        return n.data + "(" + shape(n.left) + "," + shape(n.right) + ")";
    }

    // ===================== YOUR CODE =====================

    /**
     * 3a. Adds val if it is not already present. Returns true if the tree changed. O(height).
     * Use the x = change(x) pattern above.
     *   adding 50, 30, 70, 40 in that order gives shape "50(30(-,40),70)"
     */
    public boolean add(E val) {
        return false; // TODO
    }

    /** 3b. True if val is in the tree. Write this one with a loop, no recursion. O(height). */
    public boolean contains(E val) {
        return false; // TODO
    }

    /** 3c. Smallest / largest value, or null if the tree is empty. O(height). */
    public E min() {
        return null; // TODO
    }

    public E max() {
        return null; // TODO
    }

    /**
     * 3d. Removes val if present. Returns true if the tree changed. O(height).
     * Cases:
     *   - not found ................ nothing changes
     *   - leaf ..................... parent's reference becomes null
     *   - one child ................ parent's reference skips to that child
     *   - two children ............. copy the IN-ORDER PREDECESSOR (max of the LEFT subtree)
     *                                into this node, then remove that value from the left subtree
     * (Your lecture shows predecessor or successor. The tests expect predecessor so the shapes match.)
     *
     * Example: tree "50(30(20,40(35,45)),70(60,80))", remove(30) -> "50(20(-,40(35,45)),70(60,80))"
     * Notice that in the one-child and leaf cases you can just return n.right or n.left.
     */
    public boolean remove(E val) {
        return false; // TODO
    }

    /** 3e. Height: -1 for empty, 0 for one node. Adding 1, 2, 3, 4, 5 in order gives height 4. Why? */
    public int height() {
        return 0; // TODO
    }

    /** 3f. All values in sorted order (an in-order traversal). */
    public List<E> inOrder() {
        return new ArrayList<>(); // TODO
    }

    /**
     * 3g. How many values v have low <= v <= high?
     * Do NOT visit every node: if n.data is less than low, nothing in n's left subtree can be in range,
     * so skip it (same idea on the right). With a balanced tree that is about O(log N + answer).
     */
    public int countInRange(E low, E high) {
        return 0; // TODO
    }

    /**
     * 3h. The k-th smallest value, k = 1 is the minimum. Throw IllegalArgumentException if k < 1 or k > size.
     * Easy version: build inOrder() and index into it (O(N) time and O(N) extra space).
     * Better version: do the in-order walk yourself and stop once you've counted k nodes.
     */
    public E kthSmallest(int k) {
        return null; // TODO
    }
}
