/**
 * TOPIC 9: AVL TREES (self-balancing BST)      run:  ./test.sh AVLTree
 * Lesson: lessons/09-balanced-trees.md (read it first)
 *
 * A plain BST degrades to O(N) when values arrive sorted. An AVL tree fixes that: after each add,
 * every node's balance factor = height(left) - height(right) must be -1, 0, or +1.
 * When a node hits +2 or -2, a rotation fixes it locally. Height stays about 1.44 log2(N).
 *
 * Each node STORES its height, so checking balance is O(1). Recompute a node's height after its
 * children change: height = 1 + max(height(left), height(right)), with height(null) = -1.
 *
 * The four cases (named by the path from the unbalanced node down to where the new value went):
 *
 *   LL: left-heavy, left child leans left      ->  rotateRight(n)
 *   RR: right-heavy, right child leans right   ->  rotateLeft(n)
 *   LR: left-heavy, left child leans RIGHT     ->  n.left = rotateLeft(n.left), then rotateRight(n)
 *   RL: right-heavy, right child leans LEFT    ->  n.right = rotateRight(n.right), then rotateLeft(n)
 *
 *   rotateRight(n):         n                L
 *                          / \              / \
 *                         L   C    ->      A   n
 *                        / \                  / \
 *                       A   B                B   C        (B changes parents!)
 */
public class AVLTree {
    Node root;
    int size;

    static class Node {
        int data;
        int height;      // a new leaf has height 0
        Node left;
        Node right;

        Node(int data) {
            this.data = data;
        }
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public int size() {
        return size;
    }

    public int height() {
        return height(root);
    }

    // null counts as height -1
    static int height(Node n) {
        if (n == null) {
            return -1;
        }
        return n.height;
    }

    // Shape of the tree as text: "2(1,3)" means 2 has children 1 and 3.
    public String shape() {
        return shape(root);
    }

    static String shape(Node n) {
        if (n == null) {
            return "-";
        }
        if (n.left == null && n.right == null) {
            return "" + n.data;
        }
        return n.data + "(" + shape(n.left) + "," + shape(n.right) + ")";
    }

    // Returns null if the tree is a valid AVL tree with correct stored heights, otherwise the problem.
    String checkAVL() {
        return checkAVL(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static String checkAVL(Node n, long min, long max) {
        if (n == null) {
            return null;
        }
        if (n.data <= min || n.data >= max) {
            return "BST order broken at " + n.data;
        }
        String problem = checkAVL(n.left, min, n.data);
        if (problem == null) {
            problem = checkAVL(n.right, n.data, max);
        }
        if (problem != null) {
            return problem;
        }
        int expected = 1 + Math.max(height(n.left), height(n.right));
        if (n.height != expected) {
            return "node " + n.data + " stores height " + n.height + " but really has height " + expected;
        }
        int balance = height(n.left) - height(n.right);
        if (balance < -1 || balance > 1) {
            return "node " + n.data + " has balance factor " + balance;
        }
        return null;
    }

    // ===================== YOUR CODE =====================

    /** 9a. Set n.height from its children's stored heights. Use the given height(Node) for nulls. */
    static void updateHeight(Node n) {
        // TODO
    }

    /**
     * 9b. Rotate right around n (picture above) and return the new root of this subtree.
     * Update heights afterwards: n first (it's now lower), then the new root.
     */
    static Node rotateRight(Node n) {
        return n; // TODO
    }

    /** 9c. Mirror image of rotateRight. */
    static Node rotateLeft(Node n) {
        return n; // TODO
    }

    /**
     * 9d. Update n's height. If n's balance factor is +2 or -2, do the right rotation(s) for the
     * LL / LR / RR / RL case and return the new subtree root. Otherwise return n.
     * "Leans" = compare the heights of that child's own two subtrees.
     */
    static Node rebalance(Node n) {
        return n; // TODO
    }

    /**
     * 9e. Add like a normal BST (x = change(x) pattern), ignore duplicates, keep size right.
     * The only change from BST.add: instead of "return n;" at the end, "return rebalance(n);"
     * so every node on the path back up gets checked.
     *   add 3, 2, 1  ->  "2(1,3)"      (LL)
     *   add 1, 3, 2  ->  "2(1,3)"      (RL)
     *   add 1..7 in order -> "4(2(1,3),6(5,7))"   a perfect tree, not a linked list
     */
    public boolean add(int val) {
        return false; // TODO
    }
}
