import java.util.Iterator;
import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * TOPIC 11b: EQUALS AND HASHCODE            run:  ./test.sh ListStack
 * Lesson: lessons/11-midterm-topics.md (the "equals and hashCode" section)
 *
 * The midterm's "fix Amrita's equals" question, done right. A stack stored in a LinkedList:
 * the first element of the list is the top. It never holds null.
 *
 * You may use any LinkedList method, including iterator(). Do not change either stack
 * (no pop, no removeFirst), and do not copy either stack into another collection.
 */
public class ListStack<E> {
    private LinkedList<E> elements;

    public ListStack() {
        elements = new LinkedList<>();
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public void push(E value) {
        if (value == null) {
            throw new IllegalArgumentException();
        }
        elements.addFirst(value);
    }

    public E pop() {
        if (elements.isEmpty()) {
            throw new NoSuchElementException();
        }
        return elements.removeFirst();
    }

    public int size() {
        return elements.size();
    }

    @Override
    public String toString() {
        return elements.toString();
    }

    // ===================== YOUR CODE =====================

    /*
     * 11b-1. equals: two stacks are equal when they hold equal elements in the same order.
     * Get all four parts right (each was one of the midterm's four bugs):
     *   1. The signature must OVERRIDE Object's equals. equals(ListStack<E> other) would only
     *      overload it, and HashSet, ArrayList.contains, etc. would never call it.
     *   2. Return false for null and for anything that isn't a ListStack (instanceof does both).
     *      Use ListStack<?> for the type: generics are erased, so ListStack<E> can't be checked.
     *   3. Don't change either stack. other.elements is fine to read: private means "private to
     *      the class", so inside ListStack you can use any ListStack's private fields.
     *   4. Compare elements with .equals, not == (== asks "same object?").
     * Must be O(N). Careful: LinkedList.get(i) is O(i), so a get(i) loop is O(N^2). Use iterators.
     */
    // TODO: write equals here. Put @Override above it: then the compiler tells you if you overloaded by mistake.

    /*
     * 11b-2. hashCode: equal stacks MUST have equal hash codes, or a HashSet/HashMap loses them.
     * Use the same formula as java.util.List: start at 1, then for each element from the top down,
     * hash = 31 * hash + element.hashCode().
     */
    // TODO: write hashCode here.
}
