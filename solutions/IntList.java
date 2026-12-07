import java.util.ArrayList;
import java.util.List;

/**
 * A singly linked list of ints that tracks its first node, its last node and its size.
 * All three fields must agree after every method. Most exam linked list bugs are a
 * forgotten update to last or size.
 */
public class IntList {
    private Node first;
    private Node last;
    private int size;

    private static class Node {
        private int data;
        private Node next;

        private Node(int data) {
            this.data = data;
        }

        private Node(int data, Node next) {
            this.data = data;
            this.next = next;
        }
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public IntList(int... values) {
        for (int v : values) {
            Node n = new Node(v);
            if (first == null) {
                first = n;
            } else {
                last.next = n;
            }
            last = n;
            size++;
        }
    }

    public int size() {
        return size;
    }

    public List<Integer> toList() {
        List<Integer> result = new ArrayList<>();
        Node current = first;
        while (current != null && result.size() <= size) {
            result.add(current.data);
            current = current.next;
        }
        return result;
    }

    public String toString() {
        return toList().toString();
    }

    // Returns null if first, last and size agree, otherwise a description of the problem.
    String checkInvariants() {
        int count = 0;
        Node previous = null;
        Node current = first;
        while (current != null && count <= size) {
            previous = current;
            current = current.next;
            count++;
        }
        if (count > size) {
            return "size is " + size + " but the list has more nodes than that (or a cycle)";
        }
        if (count != size) {
            return "size is " + size + " but the list has " + count + " nodes";
        }
        if (last != previous) {
            return "last does not refer to the final node";
        }
        return null;
    }

    // Returns the node object at index so tests can check that nodes were reused.
    Object nodeAt(int index) {
        Node current = first;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current;
    }

    // ===================== SOLUTIONS =====================

    //I drop matching nodes off the front first, then unlink from the node before each match
    public void removeAll(int val) {
        while (first != null && first.data == val) {
            first = first.next;
            size--;
        }
        if (first == null) {
            last = null;
            return;
        }
        Node current = first;
        while (current.next != null) {
            if (current.next.data == val) {
                current.next = current.next.next;
                size--;
            } else {
                current = current.next;
            }
        }
        last = current;
    }

    //I flip each next pointer while walking forward with a trailing pointer
    public void reverse() {
        Node previous = null;
        Node current = first;
        last = first;
        while (current != null) {
            Node next = current.next;
            current.next = previous;
            previous = current;
            current = next;
        }
        first = previous;
    }

    //I stop at the node just before the first larger value and splice after it
    public void insertSorted(int val) {
        Node n = new Node(val);
        if (first == null) {
            first = n;
            last = n;
        } else if (val <= first.data) {
            n.next = first;
            first = n;
        } else {
            Node current = first;
            while (current.next != null && current.next.data < val) {
                current = current.next;
            }
            n.next = current.next;
            current.next = n;
            if (n.next == null) {
                last = n;
            }
        }
        size++;
    }

    //I insert a copy after every original node and jump over the copy
    public void stutter() {
        Node current = first;
        while (current != null) {
            Node copy = new Node(current.data, current.next);
            current.next = copy;
            current = copy.next;
        }
        if (last != null) {
            last = last.next;
        }
        size *= 2;
    }

    //I splice each of other's nodes in after one of mine, then hang the leftovers off the end
    public void interleave(IntList other) {
        if (first == null) {
            first = other.first;
            last = other.last;
        } else {
            Node a = first;
            Node b = other.first;
            while (a != null && b != null) {
                Node aNext = a.next;
                Node bNext = b.next;
                a.next = b;
                if (aNext == null) {
                    // b keeps the rest of other's chain, so other's last is now my last
                    last = other.last;
                } else {
                    b.next = aNext;
                }
                a = aNext;
                b = bNext;
            }
        }
        size += other.size;
        other.first = null;
        other.last = null;
        other.size = 0;
    }
}
