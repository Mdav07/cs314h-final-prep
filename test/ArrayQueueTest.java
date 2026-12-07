import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

public class ArrayQueueTest {

    @Test
    void constructor() {
        ArrayQueue<String> q = new ArrayQueue<>(5);
        assertEquals(5, q.capacity());
        assertEquals(0, q.size());
        assertTrue(q.isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new ArrayQueue<String>(0));
    }

    @Test
    void firstInFirstOut() {
        ArrayQueue<String> q = new ArrayQueue<>(5);
        q.enqueue("a");
        q.enqueue("b");
        q.enqueue("c");
        assertEquals(3, q.size());
        assertFalse(q.isEmpty());
        assertEquals("a", q.peek());
        assertEquals("a", q.dequeue());
        assertEquals("b", q.dequeue());
        q.enqueue("d");
        assertEquals("c", q.dequeue());
        assertEquals("d", q.dequeue());
        assertTrue(q.isEmpty());
    }

    @Test
    void secondEnqueueDoesNotOverwriteTheFirst() {
        ArrayQueue<Integer> q = new ArrayQueue<>(4);
        q.enqueue(1);
        q.enqueue(2);
        assertEquals(1, (int) q.dequeue());
        assertEquals(2, (int) q.dequeue());
    }

    @Test
    void wrapsAroundManyTimes() {
        ArrayQueue<Integer> q = new ArrayQueue<>(3);
        int next = 0;
        int expected = 0;
        for (int round = 0; round < 50; round++) {
            q.enqueue(next++);
            q.enqueue(next++);
            assertEquals(expected++, (int) q.dequeue());
            assertEquals(expected++, (int) q.dequeue());
        }
        assertEquals(3, q.capacity(), "con must never be resized");
        assertTrue(q.isEmpty());
    }

    @Test
    void fillToCapacityAfterWrapping() {
        ArrayQueue<Integer> q = new ArrayQueue<>(3);
        q.enqueue(1);
        q.enqueue(2);
        q.dequeue();
        q.dequeue();
        q.enqueue(3);
        q.enqueue(4);
        q.enqueue(5);
        assertEquals(3, q.size());
        assertThrows(IllegalStateException.class, () -> q.enqueue(6));
        assertEquals(3, q.size(), "a failed enqueue must not change the queue");
        assertEquals(3, (int) q.dequeue());
        assertEquals(4, (int) q.dequeue());
        assertEquals(5, (int) q.dequeue());
    }

    @Test
    void emptyThrows() {
        ArrayQueue<String> q = new ArrayQueue<>(2);
        assertThrows(NoSuchElementException.class, q::dequeue);
        assertThrows(NoSuchElementException.class, q::peek);
        q.enqueue("x");
        q.dequeue();
        assertThrows(NoSuchElementException.class, q::dequeue);
        assertEquals(0, q.size());
    }

    @Test
    void holdsNull() {
        ArrayQueue<String> q = new ArrayQueue<>(3);
        q.enqueue(null);
        assertEquals(1, q.size());
        assertFalse(q.isEmpty(), "a queue holding null is not empty");
        q.enqueue("b");
        assertNull(q.peek());
        assertNull(q.dequeue());
        assertEquals("b", q.dequeue());
        assertTrue(q.isEmpty());
    }

    @Test
    void dequeueReleasesTheSlot() {
        ArrayQueue<String> q = new ArrayQueue<>(4);
        q.enqueue("a");
        q.enqueue("b");
        q.enqueue("c");
        q.dequeue();
        assertEquals(2, q.slotsInUse(), "set the dequeued slot to null");
        q.dequeue();
        q.dequeue();
        assertEquals(0, q.slotsInUse());
    }
}
