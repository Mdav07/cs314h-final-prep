import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * TOPIC 8: HUFFMAN CODING          run:  ./test.sh Huffman
 * Lesson: lessons/08-huffman.md (read it first)
 *
 * Real Huffman writes bits; here a String of '0' and '1' stands in for them so you can see what's happening.
 *
 * The algorithm (lecture slide "Huffman Coding Algorithm"):
 *   1. Count how often each character appears.
 *   2. Make a leaf for each character, priority = its count, into a priority queue.
 *   3. While the queue has 2+ trees: remove the two smallest, join them under a new internal node
 *      whose count is their sum, put that back.
 *   4. The last tree is the coding tree. Going left = 0, going right = 1.
 *      Characters live ONLY in leaves, so no code is a prefix of another (a prefix code).
 *   5. Encode by looking up each character's code. Decode by walking the tree bit by bit.
 *
 * Skipped here, but know them for the exam: the pseudo-EOF character (files are written in whole
 * bytes, so the decoder needs a special code to know where the real data ends), and ties in the
 * priority queue (java.util.PriorityQueue isn't "fair", so tied trees can come out in either order.
 * Different trees result, but every one of them gives the same total compressed length).
 */
public class Huffman {

    static class Node implements Comparable<Node> {
        final char ch;        // only meaningful in a leaf
        final int freq;
        final Node left;
        final Node right;

        // A leaf
        Node(char ch, int freq) {
            this.ch = ch;
            this.freq = freq;
            this.left = null;
            this.right = null;
        }

        // An internal node: its frequency is the sum of its children's
        Node(Node left, Node right) {
            this.ch = '\0';
            this.freq = left.freq + right.freq;
            this.left = left;
            this.right = right;
        }

        boolean isLeaf() {
            return left == null && right == null;
        }

        public int compareTo(Node other) {
            return freq - other.freq;
        }
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    // 'A' -> "01000001"
    static String toEightBits(char c) {
        String bits = Integer.toBinaryString(c);
        while (bits.length() < 8) {
            bits = "0" + bits;
        }
        return bits;
    }

    // "01000001" -> 'A'
    static char fromEightBits(String bits) {
        return (char) Integer.parseInt(bits, 2);
    }

    // ===================== YOUR CODE =====================

    /** 8a. How many times each character appears. "HAPPY HIP HOP" -> {P=4, H=3, ' '=2, A=1, I=1, O=1, Y=1} */
    public static Map<Character, Integer> frequencies(String text) {
        return new HashMap<>(); // TODO
    }

    /**
     * 8b. Build the Huffman tree with a java.util.PriorityQueue<Node> (Node is Comparable by freq).
     * The first node you remove in each round becomes the left child. Assume at least 2 distinct characters.
     */
    public static Node buildTree(Map<Character, Integer> freq) {
        return null; // TODO
    }

    /**
     * 8c. Each character's code: the path from the root to its leaf, "0" for left, "1" for right.
     * Recursive helper that carries the path so far.
     */
    public static Map<Character, String> buildCodes(Node root) {
        return new HashMap<>(); // TODO
    }

    /** 8d. Replace each character with its code. Use a StringBuilder (+= in a loop is O(N^2)). */
    public static String encode(String text, Map<Character, String> codes) {
        return ""; // TODO
    }

    /**
     * 8e. Turn bits back into text using the tree: start at the root, go left on '0' and right on '1';
     * when you land on a leaf, output its character and start again from the root.
     */
    public static String decode(String bits, Node root) {
        return ""; // TODO
    }

    /**
     * 8f. "Flatten" the tree into bits for the file header, so the receiver can rebuild it.
     * Preorder: an internal node writes "0" then its left subtree then its right subtree.
     * A leaf writes "1" followed by the 8 bits of its character (use toEightBits).
     *
     *        *
     *       / \          ->  "0" + "1"+bits('a') + "0" + "1"+bits('b') + "1"+bits('c')
     *      a   *
     *         / \
     *        b   c
     */
    public static String flatten(Node root) {
        return ""; // TODO
    }

    /**
     * 8g. Rebuild the tree from flatten's output (use fromEightBits; the frequencies don't matter, use 0).
     * Read a bit: '1' means a leaf comes next, so read 8 more bits for its character. '0' means an
     * internal node: build its left subtree, then its right subtree, recursively.
     * You need to remember your position in the string across recursive calls: pass an int[] pos
     * of length 1 (an int parameter wouldn't work: changes to it don't come back to the caller).
     */
    public static Node unflatten(String bits) {
        return null; // TODO
    }
}
