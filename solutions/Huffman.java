import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Huffman coding with Strings of '0' and '1' standing in for real bits.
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

    // ===================== SOLUTIONS =====================

    //Tally each character
    public static Map<Character, Integer> frequencies(String text) {
        Map<Character, Integer> freq = new HashMap<>();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (freq.containsKey(c)) {
                freq.put(c, freq.get(c) + 1);
            } else {
                freq.put(c, 1);
            }
        }
        return freq;
    }

    //Keep merging the two lowest-frequency trees until one is left
    public static Node buildTree(Map<Character, Integer> freq) {
        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (char c : freq.keySet()) {
            pq.add(new Node(c, freq.get(c)));
        }
        while (pq.size() > 1) {
            Node left = pq.remove();
            Node right = pq.remove();
            pq.add(new Node(left, right));
        }
        return pq.remove();
    }

    //Left adds a 0, right adds a 1; a leaf's path is its code
    public static Map<Character, String> buildCodes(Node root) {
        Map<Character, String> codes = new HashMap<>();
        buildCodes(root, "", codes);
        return codes;
    }

    private static void buildCodes(Node n, String path, Map<Character, String> codes) {
        if (n.isLeaf()) {
            codes.put(n.ch, path);
        } else {
            buildCodes(n.left, path + "0", codes);
            buildCodes(n.right, path + "1", codes);
        }
    }

    //Look up each character's code
    public static String encode(String text, Map<Character, String> codes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            sb.append(codes.get(text.charAt(i)));
        }
        return sb.toString();
    }

    //Walk down from the root bit by bit; at a leaf, write its char and jump back to the root
    public static String decode(String bits, Node root) {
        StringBuilder sb = new StringBuilder();
        Node current = root;
        for (int i = 0; i < bits.length(); i++) {
            if (bits.charAt(i) == '0') {
                current = current.left;
            } else {
                current = current.right;
            }
            if (current.isLeaf()) {
                sb.append(current.ch);
                current = root;
            }
        }
        return sb.toString();
    }

    //Preorder: 0 for an internal node, 1 plus eight bits for a leaf
    public static String flatten(Node root) {
        StringBuilder sb = new StringBuilder();
        flatten(root, sb);
        return sb.toString();
    }

    private static void flatten(Node n, StringBuilder sb) {
        if (n.isLeaf()) {
            sb.append('1');
            sb.append(toEightBits(n.ch));
        } else {
            sb.append('0');
            flatten(n.left, sb);
            flatten(n.right, sb);
        }
    }

    //Read the same preorder back; pos[0] is how far into bits I've read
    public static Node unflatten(String bits) {
        int[] pos = {0};
        return unflatten(bits, pos);
    }

    private static Node unflatten(String bits, int[] pos) {
        char marker = bits.charAt(pos[0]);
        pos[0]++;
        if (marker == '1') {
            char c = fromEightBits(bits.substring(pos[0], pos[0] + 8));
            pos[0] += 8;
            return new Node(c, 0);
        }
        Node left = unflatten(bits, pos);
        Node right = unflatten(bits, pos);
        return new Node(left, right);
    }
}
