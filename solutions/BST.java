import java.util.ArrayList;
import java.util.List;

/**
 * A binary search tree with no duplicates (a set), like TreeSet.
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

    // ===================== SOLUTIONS =====================

    //x = change(x): the helper returns the (possibly new) root of each subtree
    public boolean add(E val) {
        int oldSize = size;
        root = add(root, val);
        return size > oldSize;
    }

    private Node<E> add(Node<E> n, E val) {
        if (n == null) {
            size++;
            return new Node<>(val);
        }
        int cmp = val.compareTo(n.data);
        if (cmp < 0) {
            n.left = add(n.left, val);
        } else if (cmp > 0) {
            n.right = add(n.right, val);
        }
        return n;
    }

    //Walk down one path, no recursion needed
    public boolean contains(E val) {
        Node<E> current = root;
        while (current != null) {
            int cmp = val.compareTo(current.data);
            if (cmp == 0) {
                return true;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return false;
    }

    //Keep going left
    public E min() {
        if (root == null) {
            return null;
        }
        Node<E> current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current.data;
    }

    //Keep going right
    public E max() {
        if (root == null) {
            return null;
        }
        return max(root);
    }

    private E max(Node<E> n) {
        while (n.right != null) {
            n = n.right;
        }
        return n.data;
    }

    //Four cases: not found, leaf, one child, two children (copy in the predecessor then delete it)
    public boolean remove(E val) {
        int oldSize = size;
        root = remove(root, val);
        return size < oldSize;
    }

    private Node<E> remove(Node<E> n, E val) {
        if (n == null) {
            return null;
        }
        int cmp = val.compareTo(n.data);
        if (cmp < 0) {
            n.left = remove(n.left, val);
        } else if (cmp > 0) {
            n.right = remove(n.right, val);
        } else if (n.left == null) {
            size--;
            return n.right;
        } else if (n.right == null) {
            size--;
            return n.left;
        } else {
            E predecessor = max(n.left);
            n.data = predecessor;
            n.left = remove(n.left, predecessor);
        }
        return n;
    }

    //Same as any binary tree: -1 for empty
    public int height() {
        return height(root);
    }

    private int height(Node<E> n) {
        if (n == null) {
            return -1;
        }
        return 1 + Math.max(height(n.left), height(n.right));
    }

    //Inorder of a BST comes out sorted
    public List<E> inOrder() {
        List<E> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node<E> n, List<E> result) {
        if (n != null) {
            inOrder(n.left, result);
            result.add(n.data);
            inOrder(n.right, result);
        }
    }

    //Only go left if something smaller could still be in range, only go right if something bigger could
    public int countInRange(E low, E high) {
        return countInRange(root, low, high);
    }

    private int countInRange(Node<E> n, E low, E high) {
        if (n == null) {
            return 0;
        }
        int count = 0;
        if (n.data.compareTo(low) >= 0 && n.data.compareTo(high) <= 0) {
            count++;
        }
        if (n.data.compareTo(low) > 0) {
            count += countInRange(n.left, low, high);
        }
        if (n.data.compareTo(high) < 0) {
            count += countInRange(n.right, low, high);
        }
        return count;
    }

    //Inorder walk that counts down k and stops as soon as it hits zero
    public E kthSmallest(int k) {
        if (k < 1 || k > size) {
            throw new IllegalArgumentException("k out of range: " + k);
        }
        int[] remaining = {k};
        return kthSmallest(root, remaining);
    }

    private E kthSmallest(Node<E> n, int[] remaining) {
        if (n == null) {
            return null;
        }
        E fromLeft = kthSmallest(n.left, remaining);
        if (fromLeft != null) {
            return fromLeft;
        }
        remaining[0]--;
        if (remaining[0] == 0) {
            return n.data;
        }
        return kthSmallest(n.right, remaining);
    }
}
