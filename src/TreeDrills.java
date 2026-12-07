import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;

/**
 * TOPIC 10: TREE DRILLS (exam-style tree problems)            run:  ./test.sh TreeDrills
 * Lesson: lessons/10-tree-drills.md (read it first)
 *
 * The TA said to focus on trees, so this file is the kind of tree question finals ask:
 * change the tree's structure, walk a BST without recursion, build a tree, carry a path
 * down the tree, check a property in one pass, and write an iterator.
 *
 * Rules for every method (unless it says otherwise):
 *  - Write private recursive helpers freely. Do not add fields to TreeDrills.
 *  - Do not create new nodes unless the method builds a tree (10f). Rewire the existing ones.
 *  - Do not copy the tree into a list or array to solve a problem.
 */
public class TreeDrills implements Iterable<Integer> {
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
    // new TreeDrills(1, 2, 3, null, 4) is   1
    //                                      / \
    //                                     2   3
    //                                      \
    //                                       4
    public TreeDrills(Integer... levelOrder) {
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

    // Equal trees have equal shapes, so they get equal hash codes (the equals/hashCode contract).
    @Override
    public int hashCode() {
        return shape().hashCode();
    }

    // ===================== YOUR CODE =====================

    /**
     * 10a. WARM-UP. How many nodes have exactly one child?
     * new TreeDrills(1, 2, 3, null, 4, 5) is 1(2(-,4),3(5,-)): nodes 2 and 3, so 2.
     */
    public int countOneChild() {
        return 0; // TODO
    }

    /**
     * 10b. Remove every leaf (only the ones that are leaves right now: don't repeat).
     * 1(2(4,5),3) becomes 1(2,-). A single-node tree becomes empty.
     * Use x = change(x): the helper returns the new root of the subtree it was given.
     */
    public void removeLeaves() {
        // TODO
    }

    /**
     * 10c. This tree is a BST. Remove every value outside low..high (inclusive) and keep it a BST.
     * 8(3(1,6(4,7)),10(-,14(13,-))) trimmed to 5..13 becomes 8(6(-,7),10(-,13)).
     * Hint: if n.data < low, then n AND its whole left subtree are too small. What's left?
     * O(N) worst case. Don't create nodes, don't rebuild the tree.
     */
    public void trim(int low, int high) {
        // TODO
    }

    /**
     * 10d. Two trees are equal if they have the same shape and the same values in the same places.
     * This must OVERRIDE Object.equals, so that HashSet, ArrayList.contains, etc. use it.
     * Return false for null and for objects that aren't TreeDrills. Don't change either tree.
     * (The midterm's Stack equals question, on a tree. See lessons/11-midterm-topics.md.)
     */
    // TODO: write equals here. Get the signature exactly right.

    /**
     * 10e. This tree is a BST that contains both a and b. Return the value of their lowest common
     * ancestor: the deepest node that has both of them in its subtree (a node counts as in its
     * own subtree). In 8(3(1,6(4,7)),10(-,14(13,-))): (4, 7) is 6, (1, 7) is 3, (4, 13) is 8, (6, 4) is 6.
     * Use a loop, no recursion. O(height).
     */
    public int lowestCommonAncestor(int a, int b) {
        return 0; // TODO
    }

    /**
     * 10f. Build a BST of minimum height from a sorted array (distinct values).
     * So every result is the same: the root of each part is the value at index (lo + hi) / 2.
     * [1, 2, 3, 4, 5, 6, 7] gives 4(2(1,3),6(5,7)). [1, 2, 3, 4] gives 2(1,3(-,4)).
     * O(N). Hint: build(sorted, lo, hi) returns the root of a tree made from sorted[lo..hi].
     */
    public static TreeDrills fromSorted(int[] sorted) {
        return new TreeDrills(); // TODO: build the nodes and set the new tree's root
    }

    /**
     * 10g. Every root-to-leaf path, left to right, values separated by single spaces.
     * 1(2(4,5),3) gives ["1 2 4", "1 2 5", "1 3"]. An empty tree gives [].
     * Do it with backtracking (Lesson 6): one shared List<Integer> path that you add a value to
     * on the way down and remove it from on the way back up.
     */
    public List<String> rootToLeafPaths() {
        return new ArrayList<>(); // TODO
    }

    /**
     * 10h. Is every node AVL-balanced (left and right subtree heights differ by at most 1)?
     * Must be O(N): calling a separate height() at every node is O(N log N) to O(N^2), which loses
     * points on an exam. Hint: one helper that returns the height, or -2 meaning "unbalanced below".
     * 1(2(4,-),3) yes. 1(2(4(8,-),-),3) no: node 2 has heights 1 and -1.
     */
    public boolean isBalanced() {
        return false; // TODO
    }

    /**
     * 10i. Does this tree satisfy both heap rules (Lesson 4)?
     *   shape: complete (every level full except the last, which fills from the left)
     *   order: every child >= its parent (equal is fine)
     * 1(3(4,5),2) yes. 1(3(-,5),2) no: not complete. 1(3(2,5),4) no: 2 is under 3.
     * Hint: one level-order pass. After the first missing child, no later node may have a child.
     */
    public boolean isMinHeap() {
        return false; // TODO
    }

    /** 10j. Returns an in-order iterator (finish the class below). */
    public Iterator<Integer> iterator() {
        return new InOrderIterator();
    }

    /**
     * 10j. CHALLENGE (iterator questions are a favorite: see the hash table practice question).
     * An in-order iterator that does NOT copy the tree. Use one stack of nodes (an ArrayDeque).
     *   - The constructor pushes the root and its whole left edge: root, root.left, root.left.left...
     *   - next() pops a node, then pushes the left edge of that node's RIGHT child, then returns it.
     *   - hasNext() is O(1). Extra space is O(height). next() throws NoSuchElementException at the end.
     * In-order of 4(2(1,3),6) is 1 2 3 4 6.
     */
    private class InOrderIterator implements Iterator<Integer> {
        // TODO: fields

        private InOrderIterator() {
            // TODO
        }

        public boolean hasNext() {
            return false; // TODO
        }

        public Integer next() {
            return null; // TODO
        }
    }
}
