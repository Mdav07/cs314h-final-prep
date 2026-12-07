import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

public class BacktrackingTest {

    @Test
    void bitStrings() {
        assertEquals(Arrays.asList(""), Backtracking.bitStrings(0));
        assertEquals(Arrays.asList("0", "1"), Backtracking.bitStrings(1));
        assertEquals(Arrays.asList("00", "01", "10", "11"), Backtracking.bitStrings(2));
        List<String> eight = Backtracking.bitStrings(8);
        assertEquals(256, eight.size(), "2^8 = 256 possible bytes");
        assertEquals("00000000", eight.get(0));
        assertEquals("01000001", eight.get(65), "'A' is 65 in ASCII");
        assertEquals("11111111", eight.get(255));
    }

    @Test
    void subsets() {
        Set<List<Integer>> expected = new HashSet<>(Arrays.asList(
                Collections.emptyList(), Arrays.asList(1), Arrays.asList(2), Arrays.asList(3),
                Arrays.asList(1, 2), Arrays.asList(1, 3), Arrays.asList(2, 3), Arrays.asList(1, 2, 3)));
        List<List<Integer>> actual = Backtracking.subsets(Arrays.asList(1, 2, 3));
        assertEquals(8, actual.size());
        assertEquals(expected, new HashSet<>(actual));
        assertEquals(Arrays.asList(Collections.emptyList()), Backtracking.subsets(Collections.emptyList()));
        assertEquals(1024, Backtracking.subsets(Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9)).size());
    }

    @Test
    void permutations() {
        List<String> actual = Backtracking.permutations("abc");
        assertEquals(6, actual.size());
        assertEquals(new HashSet<>(Arrays.asList("abc", "acb", "bac", "bca", "cab", "cba")), new HashSet<>(actual));
        assertEquals(Arrays.asList(""), Backtracking.permutations(""));
        assertEquals(120, new HashSet<>(Backtracking.permutations("abcde")).size());
    }

    @Test
    void subsetSum() {
        int[] nums = {3, 34, 4, 12, 5, 2};
        assertTrue(Backtracking.subsetSum(nums, 9));
        assertTrue(Backtracking.subsetSum(nums, 34));
        assertTrue(Backtracking.subsetSum(nums, 0), "the empty subset sums to 0");
        assertFalse(Backtracking.subsetSum(nums, 30));
        assertFalse(Backtracking.subsetSum(nums, 100));
        assertTrue(Backtracking.subsetSum(nums, 60), "every number together");
    }

    @Test
    void nQueens() {
        assertEquals(1, Backtracking.countNQueens(1));
        assertEquals(0, Backtracking.countNQueens(2));
        assertEquals(0, Backtracking.countNQueens(3));
        assertEquals(2, Backtracking.countNQueens(4));
        assertEquals(4, Backtracking.countNQueens(6));
        assertEquals(92, Backtracking.countNQueens(8));
    }

    // ---------- moveChores ----------

    private static Map<String, Set<String>> chart() {
        Map<String, Set<String>> chart = new LinkedHashMap<>();
        chart.put("Sunday", new TreeSet<>(Arrays.asList("groceries", "dishes")));
        chart.put("Wednesday", new TreeSet<>(Arrays.asList("vacuuming", "dishes")));
        chart.put("Friday", new TreeSet<>(Arrays.asList("laundry")));
        return chart;
    }

    private static List<String> runMoveChores(Map<String, Set<String>> chart, String dayOff) {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            Backtracking.moveChores(chart, dayOff);
        } finally {
            System.setOut(original);
        }
        List<String> lines = new ArrayList<>();
        for (String line : captured.toString().split("\\R")) {
            if (!line.trim().isEmpty()) {
                lines.add(line.trim());
            }
        }
        return lines;
    }

    @Test
    void moveChoresFriday() {
        Map<String, Set<String>> chart = chart();
        List<String> lines = runMoveChores(chart, "Friday");
        assertEquals(new HashSet<>(Arrays.asList(
                "{Sunday=[dishes, groceries, laundry], Wednesday=[dishes, vacuuming], Friday=[]}",
                "{Sunday=[dishes, groceries], Wednesday=[dishes, laundry, vacuuming], Friday=[]}")),
                new HashSet<>(lines));
        assertEquals(2, lines.size(), "each chart printed exactly once");
        assertEquals(chart(), chart, "chart must be restored");
    }

    @Test
    void moveChoresWednesday() {
        Map<String, Set<String>> chart = chart();
        List<String> lines = runMoveChores(chart, "Wednesday");
        assertEquals(new HashSet<>(Arrays.asList(
                "{Sunday=[dishes, groceries, vacuuming], Wednesday=[], Friday=[dishes, laundry]}",
                "{Sunday=[dishes, groceries], Wednesday=[], Friday=[dishes, laundry, vacuuming]}")),
                new HashSet<>(lines));
        assertEquals(2, lines.size(), "each chart printed exactly once");
        assertEquals(chart(), chart, "chart must be restored");
    }

    @Test
    void moveChoresFourDays() {
        Map<String, Set<String>> chart = new LinkedHashMap<>();
        chart.put("Mon", new TreeSet<>(Arrays.asList("a")));
        chart.put("Tue", new TreeSet<>(Arrays.asList("b")));
        chart.put("Wed", new TreeSet<>(Arrays.asList("c")));
        chart.put("Thu", new TreeSet<>(Arrays.asList("x", "y")));
        List<String> lines = runMoveChores(chart, "Thu");
        assertEquals(9, lines.size(), "x and y each have 3 days to choose from: 3 * 3");
        assertEquals(9, new HashSet<>(lines).size(), "no chart printed twice");
        assertEquals(new TreeSet<>(Arrays.asList("x", "y")), chart.get("Thu"));
        assertEquals(new TreeSet<>(Arrays.asList("a")), chart.get("Mon"));
    }
}
