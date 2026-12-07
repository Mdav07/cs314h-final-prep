import java.util.ArrayList;
import java.util.List;

/**
 * TOPIC 1: LINKED LISTS            run:  ./test.sh IntList
 * Lesson: lessons/01-linked-lists.md (read it first)
 *
 * A singly linked list of ints that tracks its first node, its last node and its size.
 * All three fields must agree after every method. Most exam linked list bugs are a
 * forgotten update to last or size. The tests check all three after every call.
 *
 * Exam rules for every method below (same as your practice exam):
 *  - Do not use any other Java classes (no ArrayList, no arrays). Only Node.
 *  - Do not call the given helpers (toList, nodeAt...) from your solutions.
 *  - Do not use recursion.
 *  - Unless the method says so, do not create new nodes: rewire the existing ones.
 *    (The tests check that the original Node objects are still there.)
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

    // ===================== YOUR CODE =====================

    /**
     * 1a. Removes every node whose data equals val. O(N). No new nodes.
     *
     *   [3, 1, 3, 2, 3].removeAll(3)  ->  [1, 2]
     *   [3, 3].removeAll(3)           ->  []      (first AND last must become null)
     *   [1, 2].removeAll(9)           ->  [1, 2]
     *
     * Think about: what if the first node matches? Several in a row? The last one?
     */
    public void removeAll(int val) {
        // TODO
    }

    /**
     * 1b. Reverses the list in place. O(N). No new nodes.
     *
     *   [1, 2, 3, 4]  ->  [4, 3, 2, 1]
     *
     * Hint: you need three references: previous, current, and next.
     */
    public void reverse() {
        // TODO
    }

    /**
     * 1c. The list is sorted in ascending order. Adds val so it stays sorted. O(N).
     * You may create exactly one new node.
     *
     *   [1, 3, 5].insertSorted(4)  ->  [1, 3, 4, 5]
     *   [1, 3, 5].insertSorted(0)  ->  [0, 1, 3, 5]
     *   [1, 3, 5].insertSorted(9)  ->  [1, 3, 5, 9]    (last changes!)
     *   [].insertSorted(7)         ->  [7]
     */
    public void insertSorted(int val) {
        // TODO
    }

    /**
     * 1d. Replaces every element with two copies of itself. One pass, O(N).
     * You may create one new node per element.
     *
     *   [1, 2, 3]  ->  [1, 1, 2, 2, 3, 3]
     */
    public void stutter() {
        // TODO
    }

    /**
     * 1e. Moves the nodes of other into this list, alternating: one of mine, one of other's.
     * Leftover nodes of the longer list go at the end. Afterwards other is empty.
     * O(N + M). No new nodes. Assume other != this.
     *
     *   this = [1, 2, 3],  other = [10, 20, 30, 40, 50]
     *   this becomes [1, 10, 2, 20, 3, 30, 40, 50],  other becomes []
     *
     *   this = [1, 2, 3, 4],  other = [10]
     *   this becomes [1, 10, 2, 3, 4]
     *
     * Remember: you can read and change other.first / other.last / other.size directly,
     * because private means "private to the class", not "private to the object".
     */
    public void interleave(IntList other) {
        // TODO
    }
}
