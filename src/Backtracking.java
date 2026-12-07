import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * TOPIC 6: RECURSIVE BACKTRACKING  run:  ./test.sh Backtracking
 * Lesson: lessons/06-backtracking.md (read it first)
 *
 * Four of the seven code questions on your practice sets are backtracking. Every one has this shape:
 *
 *     void explore(state) {
 *         if (state is a complete answer) {   // base case
 *             record / print / return it
 *         } else {
 *             for (each choice available right now) {
 *                 if (choice is legal) {
 *                     make the choice           // change the state
 *                     explore(state)            // recurse
 *                     undo the choice           // put the state back EXACTLY how it was
 *                 }
 *             }
 *         }
 *     }
 *
 * If you build a new String / pass a new int each call (soFar + "0", index + 1), the "undo" is free
 * because the caller's copy never changed. If you mutate a shared List, Map, array or graph
 * marker, you MUST undo by hand.
 * You may write private helpers (except where a problem says not to).
 */
public class Backtracking {

    // ===================== YOUR CODE =====================

    /**
     * 6a. Warm-up from the Huffman lecture: every string of n bits, in this order:
     *   bitStrings(2)  ->  [00, 01, 10, 11]
     *   bitStrings(0)  ->  [""]   (one string: the empty one)
     * How many strings for n bits? What is the Big-O?
     */
    public static List<String> bitStrings(int n) {
        return new ArrayList<>(); // TODO
    }

    /**
     * 6b. Every subset of items, in any order. subsets([1, 2]) -> [[], [2], [1], [1, 2]] (any order).
     * Each element of each subset must appear in the same order as in items.
     * Choices at each step: skip items.get(index), or include it.
     * Careful: if you share one "chosen" list, add a COPY of it to the result, or every
     * answer will end up pointing at the same (eventually empty) list.
     */
    public static List<List<Integer>> subsets(List<Integer> items) {
        return new ArrayList<>(); // TODO
    }

    /**
     * 6c. Every ordering of the characters of s (all characters distinct), in any order.
     *   permutations("abc") -> [abc, acb, bac, bca, cab, cba]
     * Choices at each step: which remaining character goes next.
     */
    public static List<String> permutations(String s) {
        return new ArrayList<>(); // TODO
    }

    /**
     * 6d. Can some subset of nums (all positive) add up to exactly target?
     *   subsetSum([3, 34, 4, 12, 5, 2], 9)   ->  true  (4 + 5)
     *   subsetSum([3, 34, 4, 12, 5, 2], 30)  ->  false
     * Return as soon as you find one; don't keep searching.
     */
    public static boolean subsetSum(int[] nums, int target) {
        return false; // TODO
    }

    /**
     * 6e. How many ways can n queens sit on an n x n board with no two attacking each other
     * (same row, column, or diagonal)? n = 4 -> 2, n = 8 -> 92.
     * Put exactly one queen per row. Track each row's queen column in an int[n].
     * Two queens at (r1, c1) and (r2, c2) share a diagonal when |r1 - r2| == |c1 - c2|.
     */
    public static int countNQueens(int n) {
        return 0; // TODO
    }

    /**
     * 6f. THE PRACTICE EXAM QUESTION (LL, BST, and RB Questions and Solutions.pdf, problem 3).
     * Do it here BEFORE reading the solution in the PDF. Exam rules: no helper methods, no new data
     * structures, only the Map/Set/Iterator methods listed in the PDF.
     *
     * choreChart maps each day to that day's chores. Print (System.out.println(choreChart)) every chart
     * where all the chores from dayOff have moved to other days in the chart, with no day doing the
     * same chore twice. When the method finishes, choreChart must be back to its original contents.
     *
     *   {Sunday=[dishes, groceries], Wednesday=[dishes, vacuuming], Friday=[laundry]}, "Friday" prints
     *   {Sunday=[dishes, groceries, laundry], Wednesday=[dishes, vacuuming], Friday=[]}
     *   {Sunday=[dishes, groceries], Wednesday=[dishes, laundry, vacuuming], Friday=[]}
     *
     * Hint: each call moves ONE chore. Grab one from dayOff with an iterator and take it out, try it on
     * every legal day (add, recurse, remove), then put it back on dayOff before returning.
     */
    public static void moveChores(Map<String, Set<String>> choreChart, String dayOff) {
        // TODO
    }
}
