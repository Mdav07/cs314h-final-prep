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

    @Override
    public int hashCode() {
        return shape().hashCode();
    }

    // ===================== SOLUTIONS =====================

    //A node counts when exactly one of its children is null
    public int countOneChild() {
        return countOneChild(root);
    }

    private int countOneChild(Node n) {
        if (n == null) {
            return 0;
        }
        int here = 0;
        if ((n.left == null) != (n.right == null)) {
            here = 1;
        }
        return here + countOneChild(n.left) + countOneChild(n.right);
    }

    //x = change(x): a leaf returns null so its parent drops it
    public void removeLeaves() {
        root = removeLeaves(root);
    }

    private Node removeLeaves(Node n) {
        if (n == null) {
            return null;
        }
        if (n.left == null && n.right == null) {
            return null;
        }
        n.left = removeLeaves(n.left);
        n.right = removeLeaves(n.right);
        return n;
    }

    //Too small: everything on the left is too small too, so the answer is the trimmed right subtree
    public void trim(int low, int high) {
        root = trim(root, low, high);
    }

    private Node trim(Node n, int low, int high) {
        if (n == null) {
            return null;
        }
        if (n.data < low) {
            return trim(n.right, low, high);
        }
        if (n.data > high) {
            return trim(n.left, low, high);
        }
        n.left = trim(n.left, low, high);
        n.right = trim(n.right, low, high);
        return n;
    }

    //Overrides Object.equals: Object parameter, type check (which also handles null), then compare
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof TreeDrills)) {
            return false;
        }
        TreeDrills other = (TreeDrills) obj;
        return sameTree(root, other.root);
    }

    private static boolean sameTree(Node a, Node b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.data == b.data && sameTree(a.left, b.left) && sameTree(a.right, b.right);
    }

    //The first node where a and b go different ways (or that equals one of them) is the answer
    public int lowestCommonAncestor(int a, int b) {
        Node cur = root;
        while (cur != null) {
            if (a < cur.data && b < cur.data) {
                cur = cur.left;
            } else if (a > cur.data && b > cur.data) {
                cur = cur.right;
            } else {
                return cur.data;
            }
        }
        throw new NoSuchElementException();
    }

    //The middle value is the root, so both halves get the same number of nodes (give or take one)
    public static TreeDrills fromSorted(int[] sorted) {
        TreeDrills tree = new TreeDrills();
        tree.root = build(sorted, 0, sorted.length - 1);
        return tree;
    }

    private static Node build(int[] sorted, int lo, int hi) {
        if (lo > hi) {
            return null;
        }
        int mid = (lo + hi) / 2;
        Node n = new Node(sorted[mid]);
        n.left = build(sorted, lo, mid - 1);
        n.right = build(sorted, mid + 1, hi);
        return n;
    }

    //Backtracking: add the node to the path, explore, then take it back off
    public List<String> rootToLeafPaths() {
        List<String> result = new ArrayList<>();
        if (root != null) {
            paths(root, new ArrayList<>(), result);
        }
        return result;
    }

    private void paths(Node n, List<Integer> path, List<String> result) {
        path.add(n.data);
        if (n.left == null && n.right == null) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < path.size(); i++) {
                if (i > 0) {
                    sb.append(" ");
                }
                sb.append(path.get(i));
            }
            result.add(sb.toString());
        } else {
            if (n.left != null) {
                paths(n.left, path, result);
            }
            if (n.right != null) {
                paths(n.right, path, result);
            }
        }
        path.remove(path.size() - 1);
    }

    //One pass: the helper returns the height, or -2 as soon as anything below is unbalanced
    public boolean isBalanced() {
        return checkedHeight(root) != -2;
    }

    private int checkedHeight(Node n) {
        if (n == null) {
            return -1;
        }
        int left = checkedHeight(n.left);
        if (left == -2) {
            return -2;
        }
        int right = checkedHeight(n.right);
        if (right == -2) {
            return -2;
        }
        if (Math.abs(left - right) > 1) {
            return -2;
        }
        return 1 + Math.max(left, right);
    }

    //Level order: once a child is missing, no later node may have any children, and every child >= its parent
    public boolean isMinHeap() {
        if (root == null) {
            return true;
        }
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        boolean sawGap = false;
        while (!queue.isEmpty()) {
            Node n = queue.remove();
            if (n.left == null) {
                sawGap = true;
            } else {
                if (sawGap || n.left.data < n.data) {
                    return false;
                }
                queue.add(n.left);
            }
            if (n.right == null) {
                sawGap = true;
            } else {
                if (sawGap || n.right.data < n.data) {
                    return false;
                }
                queue.add(n.right);
            }
        }
        return true;
    }

    public Iterator<Integer> iterator() {
        return new InOrderIterator();
    }

    //The stack holds the nodes whose left side is done but which haven't been returned yet
    private class InOrderIterator implements Iterator<Integer> {
        private final Deque<Node> stack = new ArrayDeque<>();

        private InOrderIterator() {
            pushLeftEdge(root);
        }

        private void pushLeftEdge(Node n) {
            while (n != null) {
                stack.push(n);
                n = n.left;
            }
        }

        public boolean hasNext() {
            return !stack.isEmpty();
        }

        public Integer next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            Node n = stack.pop();
            pushLeftEdge(n.right);
            return n.data;
        }
    }
}
