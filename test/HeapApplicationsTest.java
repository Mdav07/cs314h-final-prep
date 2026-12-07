import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

public class HeapApplicationsTest {

    @Test
    void kLargestBasic() {
        assertEquals(Arrays.asList(9, 9, 7), HeapApplications.kLargest(new int[] {5, 1, 9, 3, 7, 9}, 3));
        assertEquals(Arrays.asList(4, 2), HeapApplications.kLargest(new int[] {4, 2}, 5));
        assertEquals(Collections.emptyList(), HeapApplications.kLargest(new int[] {4, 2}, 0));
        assertEquals(Arrays.asList(-1), HeapApplications.kLargest(new int[] {-5, -1, -3}, 1));
    }

    @Test
    void kLargestRandom() {
        Random rand = new Random(314);
        int[] nums = new int[1000];
        List<Integer> sorted = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) {
            nums[i] = rand.nextInt(10000) - 5000;
            sorted.add(nums[i]);
        }
        sorted.sort(Collections.reverseOrder());
        assertEquals(sorted.subList(0, 25), HeapApplications.kLargest(nums, 25));
    }

    @Test
    void runningMediansFromDiscussion() {
        assertEquals(Arrays.asList(1.0, 3.0, 3.0, 4.0, 5.0, 4.0, 4.0),
                HeapApplications.runningMedians(new int[] {1, 5, 3, 7, 9, 2, 4}));
    }

    @Test
    void runningMediansSmall() {
        assertEquals(Collections.emptyList(), HeapApplications.runningMedians(new int[0]));
        assertEquals(Arrays.asList(2.0, 2.5), HeapApplications.runningMedians(new int[] {2, 3}));
        assertEquals(Arrays.asList(5.0, 4.0, 3.0, 2.5), HeapApplications.runningMedians(new int[] {5, 3, 1, 2}));
    }

    @Test
    void runningMediansRandom() {
        Random rand = new Random(42);
        List<Integer> seen = new ArrayList<>();
        int[] nums = new int[300];
        List<Double> expected = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) {
            nums[i] = rand.nextInt(100);
            seen.add(nums[i]);
            List<Integer> copy = new ArrayList<>(seen);
            Collections.sort(copy);
            int mid = copy.size() / 2;
            if (copy.size() % 2 == 1) {
                expected.add((double) copy.get(mid));
            } else {
                expected.add((copy.get(mid - 1) + copy.get(mid)) / 2.0);
            }
        }
        assertEquals(expected, HeapApplications.runningMedians(nums));
    }
}
