import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * TOPIC 4 (part 2): USING HEAPS    run:  ./test.sh HeapApplications
 * Lesson: lessons/04-heaps.md (read it first)
 *
 * Here you USE a heap instead of building one: java.util.PriorityQueue is a binary min heap.
 *   new PriorityQueue<>()                            min heap: remove() gives the smallest
 *   new PriorityQueue<>(Collections.reverseOrder())  max heap: remove() gives the largest
 *   add O(log N), remove O(log N), peek O(1), contains O(N)
 */
public class HeapApplications {

    // ===================== YOUR CODE =====================

    /**
     * 4e. The k largest values in nums, biggest first.
     *   kLargest([5, 1, 9, 3, 7, 9], 3)  ->  [9, 9, 7]
     *   kLargest([4, 2], 5)              ->  [4, 2]   (fewer than k values: return them all)
     *
     * Do it in O(N log k), not O(N log N): keep a MIN heap of size at most k holding the best k
     * seen so far. When a new value beats the heap's smallest, swap it in.
     * Why a MIN heap when we want the LARGEST? Think about which element you need to kick out.
     */
    public static List<Integer> kLargest(int[] nums, int k) {
        return new ArrayList<>(); // TODO
    }

    /**
     * 4f. From discussion 11/13: the median after each element is read.
     *   runningMedians([1, 5, 3, 7, 9, 2, 4])  ->  [1.0, 3.0, 3.0, 4.0, 5.0, 4.0, 4.0]
     * (With an even count the median is the average of the two middle values: [1, 5] -> 3.0.)
     *
     * Keep two heaps:
     *   lower: a MAX heap of the smaller half     upper: a MIN heap of the larger half
     * After each insert, rebalance so lower has the same size as upper or one more.
     * Then the median is lower.peek(), or the average of both peeks. O(log N) per element.
     */
    public static List<Double> runningMedians(int[] nums) {
        return new ArrayList<>(); // TODO
    }
}
