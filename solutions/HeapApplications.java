import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Problems where a heap (java.util.PriorityQueue) is the right tool.
 */
public class HeapApplications {

    // ===================== SOLUTIONS =====================

    //Min heap holding the k biggest so far: anything bigger than its smallest kicks the smallest out
    public static List<Integer> kLargest(int[] nums, int k) {
        PriorityQueue<Integer> best = new PriorityQueue<>();
        for (int n : nums) {
            if (best.size() < k) {
                best.add(n);
            } else if (k > 0 && n > best.peek()) {
                best.remove();
                best.add(n);
            }
        }
        List<Integer> result = new ArrayList<>();
        while (!best.isEmpty()) {
            result.add(best.remove());
        }
        Collections.reverse(result);
        return result;
    }

    //Max heap for the smaller half, min heap for the bigger half, sizes kept within one
    public static List<Double> runningMedians(int[] nums) {
        PriorityQueue<Integer> lower = new PriorityQueue<>(Collections.reverseOrder());
        PriorityQueue<Integer> upper = new PriorityQueue<>();
        List<Double> result = new ArrayList<>();
        for (int n : nums) {
            if (lower.isEmpty() || n <= lower.peek()) {
                lower.add(n);
            } else {
                upper.add(n);
            }
            if (lower.size() > upper.size() + 1) {
                upper.add(lower.remove());
            } else if (upper.size() > lower.size()) {
                lower.add(upper.remove());
            }
            if (lower.size() > upper.size()) {
                result.add((double) lower.peek());
            } else {
                result.add((lower.peek() + upper.peek()) / 2.0);
            }
        }
        return result;
    }
}
