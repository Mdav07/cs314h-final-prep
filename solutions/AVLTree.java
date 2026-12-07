/**
 * An AVL tree of ints: a BST that rotates after each add to keep every balance factor in {-1, 0, 1}.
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

    // ===================== SOLUTIONS =====================

    //Recompute from the children's stored heights
    static void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    //Left child comes up; its right subtree moves over to become n's left
    static Node rotateRight(Node n) {
        Node newRoot = n.left;
        n.left = newRoot.right;
        newRoot.right = n;
        updateHeight(n);
        updateHeight(newRoot);
        return newRoot;
    }

    //Mirror image of rotateRight
    static Node rotateLeft(Node n) {
        Node newRoot = n.right;
        n.right = newRoot.left;
        newRoot.left = n;
        updateHeight(n);
        updateHeight(newRoot);
        return newRoot;
    }

    //Fix heights, then pick LL / LR / RR / RL by which side is heavy and which way the child leans
    static Node rebalance(Node n) {
        updateHeight(n);
        int balance = height(n.left) - height(n.right);
        if (balance > 1) {
            if (height(n.left.left) < height(n.left.right)) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        } else if (balance < -1) {
            if (height(n.right.right) < height(n.right.left)) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n;
    }

    //Normal BST add, then rebalance every node on the way back up
    public boolean add(int val) {
        int oldSize = size;
        root = add(root, val);
        return size > oldSize;
    }

    private Node add(Node n, int val) {
        if (n == null) {
            size++;
            return new Node(val);
        }
        if (val < n.data) {
            n.left = add(n.left, val);
        } else if (val > n.data) {
            n.right = add(n.right, val);
        } else {
            return n;
        }
        return rebalance(n);
    }
}
