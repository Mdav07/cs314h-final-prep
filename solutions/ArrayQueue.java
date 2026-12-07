import java.util.NoSuchElementException;

/**
 * TOPIC 11a: A FIXED-SIZE CIRCULAR QUEUE            run:  ./test.sh ArrayQueue
 */
public class ArrayQueue<E> {
    private E[] con;
    private int front;
    private int size;

    //A generic array is made as Object[] and cast; front and size are enough to find the back
    @SuppressWarnings("unchecked")
    public ArrayQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException();
        }
        con = (E[]) new Object[capacity];
        front = 0;
        size = 0;
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    public int capacity() {
        return con.length;
    }

    public int slotsInUse() {
        int count = 0;
        for (E e : con) {
            if (e != null) {
                count++;
            }
        }
        return count;
    }

    // ===================== SOLUTIONS =====================

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    //The back is size slots after the front, wrapping around with %
    public void enqueue(E value) {
        if (size == con.length) {
            throw new IllegalStateException();
        }
        con[(front + size) % con.length] = value;
        size++;
    }

    public E dequeue() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        E result = con[front];
        con[front] = null;
        front = (front + 1) % con.length;
        size--;
        return result;
    }

    public E peek() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return con[front];
    }
}
