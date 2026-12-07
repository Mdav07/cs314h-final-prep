import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class HuffmanTest {

    private static final String LECTURE = "HAPPY HIP HOP";

    @Test
    void frequencies() {
        Map<Character, Integer> expected = new HashMap<>();
        expected.put('P', 4);
        expected.put('H', 3);
        expected.put(' ', 2);
        expected.put('A', 1);
        expected.put('I', 1);
        expected.put('O', 1);
        expected.put('Y', 1);
        assertEquals(expected, Huffman.frequencies(LECTURE));
        assertTrue(Huffman.frequencies("").isEmpty());
    }

    @Test
    void buildTreeRootHasTotalCount() {
        Huffman.Node root = Huffman.buildTree(Huffman.frequencies(LECTURE));
        assertNotNull(root);
        assertEquals(13, root.freq);
        assertFalse(root.isLeaf());
    }

    @Test
    void codesArePrefixFree() {
        Map<Character, String> codes = Huffman.buildCodes(Huffman.buildTree(Huffman.frequencies(LECTURE)));
        assertEquals(7, codes.size());
        List<String> all = new ArrayList<>(codes.values());
        for (String a : all) {
            for (String b : all) {
                if (a != b) {
                    assertFalse(b.startsWith(a), a + " is a prefix of " + b);
                }
            }
        }
    }

    @Test
    void frequentCharactersGetShorterCodes() {
        Map<Character, String> codes = Huffman.buildCodes(Huffman.buildTree(Huffman.frequencies(LECTURE)));
        assertTrue(codes.get('P').length() <= codes.get('Y').length());
        assertTrue(codes.get('H').length() <= codes.get('O').length());
    }

    @Test
    void buildCodesOnAHandBuiltTree() {
        Huffman.Node root = new Huffman.Node(
                new Huffman.Node('a', 5),
                new Huffman.Node(new Huffman.Node('b', 1), new Huffman.Node('c', 2)));
        Map<Character, String> codes = Huffman.buildCodes(root);
        assertEquals("0", codes.get('a'));
        assertEquals("10", codes.get('b'));
        assertEquals("11", codes.get('c'));
    }

    @Test
    void encodedLengthIsOptimal() {
        Map<Character, String> codes = Huffman.buildCodes(Huffman.buildTree(Huffman.frequencies(LECTURE)));
        String bits = Huffman.encode(LECTURE, codes);
        assertEquals(34, bits.length(), "ASCII would need 104 bits; Huffman needs 34 (any tie-breaking)");
    }

    @Test
    void encodeWithKnownCodes() {
        Map<Character, String> codes = new HashMap<>();
        codes.put('a', "0");
        codes.put('b', "10");
        codes.put('c', "11");
        assertEquals("0101100", Huffman.encode("abcaa", codes));
    }

    @Test
    void decodeWithKnownTree() {
        Huffman.Node root = new Huffman.Node(
                new Huffman.Node('a', 5),
                new Huffman.Node(new Huffman.Node('b', 1), new Huffman.Node('c', 2)));
        assertEquals("abcaa", Huffman.decode("0101100", root));
        assertEquals("", Huffman.decode("", root));
    }

    @Test
    void roundTrip() {
        String[] texts = {LECTURE, "abracadabra", "the quick brown fox jumps over the lazy dog", "aaaaaaaab"};
        for (String text : texts) {
            Huffman.Node root = Huffman.buildTree(Huffman.frequencies(text));
            String bits = Huffman.encode(text, Huffman.buildCodes(root));
            assertEquals(text, Huffman.decode(bits, root), "round trip of \"" + text + "\"");
            assertTrue(bits.length() < text.length() * 8, "should beat 8 bits per character");
        }
    }

    @Test
    void flattenHandBuiltTree() {
        Huffman.Node root = new Huffman.Node(
                new Huffman.Node('a', 5),
                new Huffman.Node(new Huffman.Node('b', 1), new Huffman.Node('c', 2)));
        String expected = "0" + "1" + "01100001" + "0" + "1" + "01100010" + "1" + "01100011";
        assertEquals(expected, Huffman.flatten(root));
    }

    @Test
    void unflattenHandBuiltTree() {
        String bits = "0" + "1" + "01100001" + "0" + "1" + "01100010" + "1" + "01100011";
        Huffman.Node root = Huffman.unflatten(bits);
        assertEquals('a', root.left.ch);
        assertTrue(root.left.isLeaf());
        assertEquals('b', root.right.left.ch);
        assertEquals('c', root.right.right.ch);
    }

    @Test
    void sendAndReceive() {
        // Sender: header (flattened tree) then data. Receiver: rebuild tree from the header, decode the rest.
        String text = "mississippi river";
        Huffman.Node root = Huffman.buildTree(Huffman.frequencies(text));
        String header = Huffman.flatten(root);
        String data = Huffman.encode(text, Huffman.buildCodes(root));

        Huffman.Node rebuilt = Huffman.unflatten(header);
        assertEquals(header, Huffman.flatten(rebuilt));
        assertEquals(text, Huffman.decode(data, rebuilt));
    }
}
