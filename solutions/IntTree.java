import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * A plain binary tree of ints (NOT a binary search tree unless a method says so).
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

    // ===================== SOLUTIONS =====================

    //Root, then left subtree, then right subtree
    public List<Integer> preOrder() {
        List<Integer> result = new ArrayList<>();
        preOrder(root, result);
        return result;
    }

    private void preOrder(Node n, List<Integer> result) {
        if (n != null) {
            result.add(n.data);
            preOrder(n.left, result);
            preOrder(n.right, result);
        }
    }

    //Left subtree, then root, then right subtree
    public List<Integer> inOrder() {
        List<Integer> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node n, List<Integer> result) {
        if (n != null) {
            inOrder(n.left, result);
            result.add(n.data);
            inOrder(n.right, result);
        }
    }

    //Left subtree, then right subtree, then root
    public List<Integer> postOrder() {
        List<Integer> result = new ArrayList<>();
        postOrder(root, result);
        return result;
    }

    private void postOrder(Node n, List<Integer> result) {
        if (n != null) {
            postOrder(n.left, result);
            postOrder(n.right, result);
            result.add(n.data);
        }
    }

    //BFS with a queue: take one node off the front, put its children on the back
    public List<Integer> levelOrder() {
        List<Integer> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node n = queue.remove();
            result.add(n.data);
            if (n.left != null) {
                queue.add(n.left);
            }
            if (n.right != null) {
                queue.add(n.right);
            }
        }
        return result;
    }

    //Empty tree is -1 so a leaf comes out as 1 + max(-1, -1) = 0
    public int height() {
        return height(root);
    }

    private int height(Node n) {
        if (n == null) {
            return -1;
        }
        return 1 + Math.max(height(n.left), height(n.right));
    }

    //A leaf counts 1, everything else adds up its children
    public int countLeaves() {
        return countLeaves(root);
    }

    private int countLeaves(Node n) {
        if (n == null) {
            return 0;
        } else if (n.left == null && n.right == null) {
            return 1;
        } else {
            return countLeaves(n.left) + countLeaves(n.right);
        }
    }

    //A node fails if exactly one child is null
    public boolean isFull() {
        return isFull(root);
    }

    private boolean isFull(Node n) {
        if (n == null) {
            return true;
        }
        if ((n.left == null) != (n.right == null)) {
            return false;
        }
        return isFull(n.left) && isFull(n.right);
    }

    //BFS that also enqueues null children: once I see a gap, any later real node means not complete
    public boolean isComplete() {
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        boolean seenGap = false;
        while (!queue.isEmpty()) {
            Node n = queue.remove();
            if (n == null) {
                seenGap = true;
            } else {
                if (seenGap) {
                    return false;
                }
                queue.add(n.left);
                queue.add(n.right);
            }
        }
        return true;
    }

    //Count depth down from the root and only add values at the target depth
    public int sumAtDepth(int depth) {
        return sumAtDepth(root, depth);
    }

    private int sumAtDepth(Node n, int depthLeft) {
        if (n == null) {
            return 0;
        } else if (depthLeft == 0) {
            return n.data;
        } else {
            return sumAtDepth(n.left, depthLeft - 1) + sumAtDepth(n.right, depthLeft - 1);
        }
    }

    //Subtract as I go down; succeed only at a leaf with exactly zero left
    public boolean hasPathSum(int target) {
        return hasPathSum(root, target);
    }

    private boolean hasPathSum(Node n, int remaining) {
        if (n == null) {
            return false;
        }
        remaining -= n.data;
        if (n.left == null && n.right == null) {
            return remaining == 0;
        }
        return hasPathSum(n.left, remaining) || hasPathSum(n.right, remaining);
    }

    //Swap children at every node
    public void mirror() {
        mirror(root);
    }

    private void mirror(Node n) {
        if (n != null) {
            Node temp = n.left;
            n.left = n.right;
            n.right = temp;
            mirror(n.left);
            mirror(n.right);
        }
    }

    //Every node has to fit inside the (min, max) window set by ALL its ancestors, not just its parent
    public boolean isValidBST() {
        return isValidBST(root, null, null);
    }

    private boolean isValidBST(Node n, Integer min, Integer max) {
        if (n == null) {
            return true;
        }
        if (min != null && n.data <= min) {
            return false;
        }
        if (max != null && n.data >= max) {
            return false;
        }
        return isValidBST(n.left, min, n.data) && isValidBST(n.right, n.data, max);
    }

    //Preorder's first value is the root; its spot in the inorder splits left and right subtrees
    public static IntTree fromPreAndInOrder(int[] pre, int[] in) {
        IntTree tree = new IntTree();
        tree.root = build(pre, 0, pre.length - 1, in, 0, in.length - 1);
        return tree;
    }

    private static Node build(int[] pre, int preLo, int preHi, int[] in, int inLo, int inHi) {
        if (preLo > preHi) {
            return null;
        }
        Node n = new Node(pre[preLo]);
        int rootIndex = inLo;
        while (in[rootIndex] != pre[preLo]) {
            rootIndex++;
        }
        int leftSize = rootIndex - inLo;
        n.left = build(pre, preLo + 1, preLo + leftSize, in, inLo, rootIndex - 1);
        n.right = build(pre, preLo + leftSize + 1, preHi, in, rootIndex + 1, inHi);
        return n;
    }
}
