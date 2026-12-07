import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class ListStackTest {

    // Pushes in order, so the LAST value given ends up on top
    @SafeVarargs
    private static <E> ListStack<E> stackOf(E... values) {
        ListStack<E> s = new ListStack<>();
        for (E v : values) {
            s.push(v);
        }
        return s;
    }

    @Test
    void equalStacks() {
        assertTrue(stackOf(1, 2, 3).equals(stackOf(1, 2, 3)));
        assertTrue(stackOf().equals(stackOf()));
        ListStack<Integer> s = stackOf(4, 5);
        assertTrue(s.equals(s));
    }

    @Test
    void differentStacks() {
        assertFalse(stackOf(1, 2, 3).equals(stackOf(3, 2, 1)), "same elements, different order");
        assertFalse(stackOf(1, 2, 3).equals(stackOf(1, 2)), "different sizes");
        assertFalse(stackOf(1, 2).equals(stackOf(1, 2, 3)));
        assertFalse(stackOf(1, 2, 3).equals(stackOf(1, 9, 3)));
        assertFalse(stackOf().equals(stackOf(1)));
    }

    @Test
    void nullAndOtherTypesAreFalse() {
        assertFalse(stackOf(1).equals(null), "null must give false, not an exception");
        assertFalse(stackOf(1).equals(new LinkedList<>(Arrays.asList(1))), "a LinkedList is not a ListStack");
        assertFalse(stackOf("a").equals("a"));
    }

    @Test
    void overridesObjectEquals() {
        Object a = stackOf(1, 2);
        Object b = stackOf(1, 2);
        assertTrue(a.equals(b), "called through an Object variable: only an override runs here");
        List<ListStack<Integer>> list = new ArrayList<>();
        list.add(stackOf(1, 2));
        assertTrue(list.contains(stackOf(1, 2)), "ArrayList.contains calls equals(Object)");
    }

    @Test
    void usesEqualsNotDoubleEquals() {
        ListStack<String> a = new ListStack<>();
        ListStack<String> b = new ListStack<>();
        a.push(new String("hook"));
        b.push(new String("hook"));
        assertTrue(a.equals(b), "two different String objects with the same characters are equal");
        ListStack<Integer> c = new ListStack<>();
        ListStack<Integer> d = new ListStack<>();
        c.push(Integer.valueOf(1000));
        d.push(Integer.valueOf(1000));
        assertTrue(c.equals(d), "Integers outside -128..127 are different objects: use .equals");
    }

    @Test
    void doesNotChangeEitherStack() {
        ListStack<Integer> a = stackOf(1, 2, 3);
        ListStack<Integer> b = stackOf(1, 2, 3);
        a.equals(b);
        b.equals(a);
        assertEquals("[3, 2, 1]", a.toString());
        assertEquals("[3, 2, 1]", b.toString());
        ListStack<Integer> c = stackOf(1, 2, 4);
        a.equals(c);
        assertEquals("[4, 2, 1]", c.toString(), "a failed comparison must not change the stack either");
    }

    @Test
    void emptyStacksOfDifferentTypesAreEqual() {
        ListStack<String> s = new ListStack<>();
        ListStack<Integer> t = new ListStack<>();
        assertTrue(s.equals(t), "generics are erased: at runtime both are just empty ListStacks");
    }

    @Test
    void largeStacksAreFast() {
        ListStack<Integer> a = new ListStack<>();
        ListStack<Integer> b = new ListStack<>();
        for (int i = 0; i < 200_000; i++) {
            a.push(i);
            b.push(i);
        }
        long start = System.nanoTime();
        assertTrue(a.equals(b));
        long ms = (System.nanoTime() - start) / 1_000_000;
        assertTrue(ms < 1000, "took " + ms + " ms: a get(i) loop on a LinkedList is O(N^2). Use iterators.");
    }

    @Test
    void hashCodeMatchesEquals() {
        assertEquals(stackOf(1, 2, 3).hashCode(), stackOf(1, 2, 3).hashCode());
        assertEquals(Arrays.asList(3, 2, 1).hashCode(), stackOf(1, 2, 3).hashCode(), "use the List formula, top first");
        assertEquals(1, stackOf().hashCode());
        Set<ListStack<String>> set = new HashSet<>();
        set.add(stackOf("x", "y"));
        assertTrue(set.contains(stackOf("x", "y")), "HashSet needs both equals and hashCode");
        assertFalse(set.contains(stackOf("y", "x")));
    }
}
