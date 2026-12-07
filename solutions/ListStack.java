import java.util.Iterator;
import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * TOPIC 11b: EQUALS AND HASHCODE            run:  ./test.sh ListStack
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

    // ===================== SOLUTIONS =====================

    //Object parameter so it overrides; instanceof handles null; iterators keep it O(N) and change nothing
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ListStack<?>)) {
            return false;
        }
        ListStack<?> other = (ListStack<?>) obj;
        if (elements.size() != other.elements.size()) {
            return false;
        }
        Iterator<E> mine = elements.iterator();
        Iterator<?> theirs = other.elements.iterator();
        while (mine.hasNext()) {
            if (!mine.next().equals(theirs.next())) {
                return false;
            }
        }
        return true;
    }

    //Same formula as List.hashCode, so equal stacks always get equal hash codes
    @Override
    public int hashCode() {
        int hash = 1;
        for (E value : elements) {
            hash = 31 * hash + value.hashCode();
        }
        return hash;
    }
}
