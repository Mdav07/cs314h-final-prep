import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * TOPIC 2: BINARY TREES            run:  ./test.sh IntTree
 * Lesson: lessons/02-binary-trees.md (read it first)
 *
 * A plain binary tree of ints (NOT a binary search tree unless a method says so).
 *
 * The recipe for almost every tree method:
 *     public X method()          { return method(root); }       // public kicks it off
 *     private X method(Node n) {
 *         if (n == null) return <answer for an empty tree>;      // base case
 *         ... combine method(n.left) and method(n.right) with n.data ...
 *     }
 * Write private recursive helpers freely. Do not add fields.
 */
public class IntTree {
    private Node root;

    private static class Node {
        private int data;
        private Node left;
        private Node right;

        private Node(int data) {
            this.data = data;
        }
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    // Builds a tree from level order, where null means "no node here".
    // new IntTree(1, 2, 3, null, 4) is   1
    //                                   / \
    //                                  2   3
    //                                   \
    //                                    4
    public IntTree(Integer... levelOrder) {
        if (levelOrder.length == 0 || levelOrder[0] == null) {
            return;
        }
        root = new Node(levelOrder[0]);
        Queue<Node> parents = new LinkedList<>();
        parents.add(root);
        int i = 1;
        while (i < levelOrder.length) {
            Node parent = parents.remove();
            if (levelOrder[i] != null) {
                parent.left = new Node(levelOrder[i]);
                parents.add(parent.left);
            }
            i++;
            if (i < levelOrder.length && levelOrder[i] != null) {
                parent.right = new Node(levelOrder[i]);
                parents.add(parent.right);
            }
            i++;
        }
    }

    // Shape of the tree as text: "1(2(-,4),3)" means 1 has children 2 and 3, and 2 has only a right child 4.
    public String shape() {
        return shape(root);
    }

    private static String shape(Node n) {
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
     * 2a. The three depth-first traversals. Write a private recursive helper that adds to a list.
     *
     *          1
     *         / \         preOrder  = [1, 2, 4, 5, 3]   (node, left, right)
     *        2   3        inOrder   = [4, 2, 5, 1, 3]   (left, node, right)
     *       / \           postOrder = [4, 5, 2, 3, 1]   (left, right, node)
     *      4   5
     */
    public List<Integer> preOrder() {
        return new ArrayList<>(); // TODO
    }

    public List<Integer> inOrder() {
        return new ArrayList<>(); // TODO
    }

    public List<Integer> postOrder() {
        return new ArrayList<>(); // TODO
    }

    /**
     * 2b. Level-order (breadth-first) traversal: [1, 2, 3, 4, 5] for the tree above.
     * This one is NOT recursive. Use a Queue<Node> (new LinkedList<>()).
     */
    public List<Integer> levelOrder() {
        return new ArrayList<>(); // TODO
    }

    /**
     * 2c. Height = edges on the longest root-to-leaf path. Empty tree is -1, a single node is 0.
     * The tree above has height 2.
     */
    public int height() {
        return 0; // TODO
    }

    /** 2d. Number of nodes with no children. The tree above has 3 (4, 5, 3). */
    public int countLeaves() {
        return 0; // TODO
    }

    /**
     * 2e. Full: every node has 0 or 2 children. The tree above is full.
     * new IntTree(1, 2) is not (1 has exactly one child). The empty tree is full.
     */
    public boolean isFull() {
        return false; // TODO
    }

    /**
     * 2f. Complete: every level is full except maybe the last, and the last level is filled
     * from the LEFT with no gaps. This is the shape a heap must have.
     *   new IntTree(1, 2, 3, 4)          -> true
     *   new IntTree(1, 2, 3, null, 4)    -> false (gap where 2's left child should be)
     *   new IntTree(1, null, 2)          -> false
     * Hint: BFS, but also enqueue null children. After you dequeue your first null,
     * any real node you see later means there was a gap.
     * Trap: ArrayDeque does not allow nulls. Use LinkedList as your queue.
     */
    public boolean isComplete() {
        return false; // TODO
    }

    /** 2g. Sum of all values at the given depth (root is depth 0). Tree above: sumAtDepth(2) == 9. */
    public int sumAtDepth(int depth) {
        return 0; // TODO
    }

    /**
     * 2h. True if some ROOT-TO-LEAF path adds up to target. Tree above: 7 (1+2+4) yes, 4 (1+3) yes,
     * 3 (1+2) no, because 2 is not a leaf. Empty tree: false.
     */
    public boolean hasPathSum(int target) {
        return false; // TODO
    }

    /** 2i. Swap left and right at every node, in place. Tree above becomes 1(3,2(5,4)). */
    public void mirror() {
        // TODO
    }

    /**
     * 2j. Is this tree a valid BST (left subtree all smaller, right subtree all larger, no duplicates)?
     *
     *        5
     *       / \         Every node is in order with its parent, but 6 is in 5's LEFT subtree.
     *      3   8        So this is NOT a BST. Checking only n.left.data < n.data < n.right.data
     *       \           is the classic wrong answer.
     *        6
     *
     * Hint: pass down the range (min, max) each node has to fall into. Integer lets you use null for "no limit".
     */
    public boolean isValidBST() {
        return false; // TODO
    }

    /**
     * 2k. CHALLENGE. Rebuild a tree from its preorder and inorder traversals (all values distinct).
     *   pre = [1, 2, 4, 5, 3], in = [4, 2, 5, 1, 3]  ->  the tree drawn at 2a.
     * Do it on paper first: pre[0] is the root. Find it in the inorder: everything to its left is
     * the left subtree, everything to its right is the right subtree. Recurse.
     * Build nodes directly: IntTree tree = new IntTree(); tree.root = ...;
     */
    public static IntTree fromPreAndInOrder(int[] pre, int[] in) {
        return new IntTree(); // TODO
    }
}
