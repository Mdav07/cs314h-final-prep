import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Recursive backtracking: choose, explore, un-choose.
 */
public class Backtracking {

    // ===================== SOLUTIONS =====================

    //Each position is a choice between '0' and '1'
    public static List<String> bitStrings(int n) {
        List<String> result = new ArrayList<>();
        bitStrings(n, "", result);
        return result;
    }

    private static void bitStrings(int n, String soFar, List<String> result) {
        if (soFar.length() == n) {
            result.add(soFar);
        } else {
            bitStrings(n, soFar + "0", result);
            bitStrings(n, soFar + "1", result);
        }
    }

    //Each item is a choice: leave it out or put it in
    public static List<List<Integer>> subsets(List<Integer> items) {
        List<List<Integer>> result = new ArrayList<>();
        subsets(items, 0, new ArrayList<>(), result);
        return result;
    }

    private static void subsets(List<Integer> items, int index, List<Integer> chosen, List<List<Integer>> result) {
        if (index == items.size()) {
            result.add(new ArrayList<>(chosen));
        } else {
            subsets(items, index + 1, chosen, result);
            chosen.add(items.get(index));
            subsets(items, index + 1, chosen, result);
            chosen.remove(chosen.size() - 1);
        }
    }

    //Pick each remaining letter to go next
    public static List<String> permutations(String s) {
        List<String> result = new ArrayList<>();
        permutations("", s, result);
        return result;
    }

    private static void permutations(String soFar, String remaining, List<String> result) {
        if (remaining.isEmpty()) {
            result.add(soFar);
        } else {
            for (int i = 0; i < remaining.length(); i++) {
                String rest = remaining.substring(0, i) + remaining.substring(i + 1);
                permutations(soFar + remaining.charAt(i), rest, result);
            }
        }
    }

    //Use nums[index] or skip it; stop early once target hits zero
    public static boolean subsetSum(int[] nums, int target) {
        return subsetSum(nums, 0, target);
    }

    private static boolean subsetSum(int[] nums, int index, int target) {
        if (target == 0) {
            return true;
        } else if (index == nums.length) {
            return false;
        } else {
            return subsetSum(nums, index + 1, target - nums[index])
                    || subsetSum(nums, index + 1, target);
        }
    }

    //One queen per row; try each column that no earlier queen attacks
    public static int countNQueens(int n) {
        return countNQueens(new int[n], 0);
    }

    private static int countNQueens(int[] queenCol, int row) {
        if (row == queenCol.length) {
            return 1;
        }
        int count = 0;
        for (int col = 0; col < queenCol.length; col++) {
            if (safe(queenCol, row, col)) {
                queenCol[row] = col;
                count += countNQueens(queenCol, row + 1);
            }
        }
        return count;
    }

    private static boolean safe(int[] queenCol, int row, int col) {
        for (int r = 0; r < row; r++) {
            if (queenCol[r] == col || Math.abs(queenCol[r] - col) == row - r) {
                return false;
            }
        }
        return true;
    }

    //Take one chore off the day off, try it on every legal day, then put everything back
    public static void moveChores(Map<String, Set<String>> choreChart, String dayOff) {
        if (choreChart.get(dayOff).isEmpty()) {
            System.out.println(choreChart);
        } else {
            Iterator<String> it = choreChart.get(dayOff).iterator();
            String chore = it.next();
            it.remove();
            for (String day : choreChart.keySet()) {
                if (!day.equals(dayOff) && !choreChart.get(day).contains(chore)) {
                    choreChart.get(day).add(chore);
                    moveChores(choreChart, dayOff);
                    choreChart.get(day).remove(chore);
                }
            }
            choreChart.get(dayOff).add(chore);
        }
    }
}
