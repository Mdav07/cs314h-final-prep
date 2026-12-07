# Lesson 6: Recursive Backtracking

> **Exercise:** `src/Backtracking.java` · **Run:** `./test.sh Backtracking` · **Time:** ~1.5 h
> **Previous:** [← Lesson 5: Hash tables](05-hash-tables.md) · **Next:** [Lesson 7: Graphs →](07-graphs.md)

**This is the most important lesson.** 4 of the 7 code questions on the practice sets are backtracking (one here, three on graphs in Lesson 7).

---

## The idea

Some problems are a series of **choices**: which chore goes on which day, which letter comes next, take this item or skip it. Backtracking tries every choice, one decision at a time:

1. **Choose** one option (change the state).
2. **Explore**: recurse to make the remaining decisions.
3. **Un-choose**: undo the change, so the next option starts from the same state.

## The template

```java
void explore(state) {
    if (state is a complete answer) {      // base case
        record / print / count it
    } else {
        for (each choice available now) {
            if (choice is legal) {          // prune: skip choices that can't work
                make the choice;            // CHOOSE
                explore(state);             // EXPLORE
                undo the choice;            // UN-CHOOSE: put it back EXACTLY
            }
        }
    }
}
```

---

## Picture it as a tree of decisions

**All subsets of [1, 2, 3]**: at each level, decide one item: skip it or take it.

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    R["[ ]"] -->|"skip 1"| A["[ ]"]
    R -->|"take 1"| B["[1]"]
    A -->|"skip 2"| C["[ ]"]
    A -->|"take 2"| D["[2]"]
    B -->|"skip 2"| E["[1]"]
    B -->|"take 2"| F["[1, 2]"]
    C -->|"skip 3"| L1["[ ]"]
    C -->|"take 3"| L2["[3]"]
    D -->|"skip 3"| L3["[2]"]
    D -->|"take 3"| L4["[2, 3]"]
    E -->|"skip 3"| L5["[1]"]
    E -->|"take 3"| L6["[1, 3]"]
    F -->|"skip 3"| L7["[1, 2]"]
    F -->|"take 3"| L8["[1, 2, 3]"]
    classDef leaf fill:#b7e4c7,stroke:#2d6a4f,color:#000
    class L1,L2,L3,L4,L5,L6,L7,L8 leaf
```

- Each **call** is a node; each **choice** is an edge; the **leaves** (green) are complete answers.
- The recursion walks this tree depth-first. "Un-choose" is what lets it go back up and try the other branch.
- 3 decisions with 2 options each → 2³ = 8 leaves. N items → **O(2ᴺ)**.

```java
private static void subsets(List<Integer> items, int index, List<Integer> chosen, List<List<Integer>> result) {
    if (index == items.size()) {
        result.add(new ArrayList<>(chosen));     // a COPY: chosen keeps changing
    } else {
        subsets(items, index + 1, chosen, result);          // skip items[index]
        chosen.add(items.get(index));                       // choose
        subsets(items, index + 1, chosen, result);          // explore
        chosen.remove(chosen.size() - 1);                   // un-choose
    }
}
```

**Permutations of "abc"**: at each level, choose which remaining letter goes next.

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    R["''"] --> A["a"]
    R --> B["b"]
    R --> C["c"]
    A --> AB["ab"] --> ABC["abc"]
    A --> AC["ac"] --> ACB["acb"]
    B --> BA["ba"] --> BAC["bac"]
    B --> BC["bc"] --> BCA["bca"]
    C --> CA["ca"] --> CAB["cab"]
    C --> CB["cb"] --> CBA["cba"]
    classDef leaf fill:#b7e4c7,stroke:#2d6a4f,color:#000
    class ABC,ACB,BAC,BCA,CAB,CBA leaf
```

3 choices, then 2, then 1: 3! = 6 leaves. N letters → **O(N!)**.

---

## When do you need to undo?

| State | Example | Undo needed? |
|---|---|---|
| New value per call | `explore(soFar + "0")`, `explore(index + 1)` | **No**: the caller's copy never changed |
| Shared object you mutate | a `List`, `Map`, `Set`, array, a graph vertex's `scratch` | **Yes**, by hand, every time |

What happens if you forget, in the chore problem:

```
Correct output                                  Forgot to remove laundry from Sunday
{Sunday=[dishes, groceries, laundry],           {Sunday=[dishes, groceries, laundry],
 Wednesday=[dishes, vacuuming], Friday=[]}       Wednesday=[dishes, vacuuming], Friday=[]}
{Sunday=[dishes, groceries],                    {Sunday=[dishes, groceries, laundry],      ← still there
 Wednesday=[dishes, laundry, vacuuming], ...}    Wednesday=[dishes, laundry, vacuuming], ...}
```

---

## Four kinds of answer, four base cases

| You're asked to | Base case | Combine the recursive calls by |
|---|---|---|
| **Print / collect all** solutions | print or add a copy | just keep looping |
| **Count** solutions | `return 1` | `count += explore(...)` |
| Is there **any** solution? | `return true` | `if (explore(...)) return true;` (stop early) |
| The **best** solution | return its value | keep the min / max; use a sentinel (like `INFINITY` or `-1`) for "none" |

---

## Pruning: N-Queens (exercise 6e)

Place one queen per row. Before placing in a column, check that no earlier queen attacks that square. A bad partial board is cut off right away instead of being explored to the bottom.

```
row 0:  Q . . .      try col 0
row 1:  . . Q .      cols 0, 1 attacked; col 2 OK
row 2:  . . . .      every column attacked → dead end: un-choose row 1, try col 3
...
One of the 2 solutions for n = 4:
        . Q . .
        . . . Q
        Q . . .
        . . Q .
```

Two queens at (r1, c1) and (r2, c2) share a diagonal when `|r1 − r2| == |c1 − c2|`.

---

## Walkthrough: the practice exam's chore chart (exercise 6f)

`{Sunday=[dishes, groceries], Wednesday=[dishes, vacuuming], Friday=[laundry]}`, day off = Friday.

Each call moves **one** chore off the day off. The base case is "the day off has no chores left".

```
moveChores(chart, Friday)                 Friday has [laundry]
│   take laundry off Friday               Friday = []
├── Sunday? doesn't have laundry → add it
│   └── moveChores(chart, Friday)         Friday empty → PRINT {Sunday=[dishes, groceries, laundry], ...}
│   remove laundry from Sunday            ← undo
├── Wednesday? doesn't have laundry → add it
│   └── moveChores(chart, Friday)         PRINT {..., Wednesday=[dishes, laundry, vacuuming], ...}
│   remove laundry from Wednesday         ← undo
├── Friday? it's the day off → skip
└── put laundry back on Friday            ← undo the first step: chart is back to the original
```

With two chores on the day off, each call handles one chore and the recursion handles the rest, so the tree just gets one more level.

---

## Cost

Exponential, since that's the size of the decision tree: 2ᴺ subsets, N! permutations, (number of days)^(number of chores). Pruning cuts branches early but doesn't change the worst case.

---

## Traps

- Adding the shared list itself to the result instead of a **copy**: every answer ends up being the same (empty) list.
- Undoing in the wrong place: un-choose goes right after the recursive call, inside the loop.
- In the chore problem, putting the taken-off chore back **inside** the loop instead of after it.
- Exam rules like "no helper methods" mean the public method itself must be the recursive one; check how much state you can carry in its parameters.

---

## Exercises: `src/Backtracking.java`

| # | Method | Pattern |
|---|---|---|
| 6a | `bitStrings` | collect all, strings undo themselves |
| 6b | `subsets` | collect all, shared list (needs undo + copy) |
| 6c | `permutations` | collect all, choose the next letter |
| 6d | `subsetSum` | is there any? (stop early) |
| 6e | `countNQueens` | count, with pruning |
| 6f | `moveChores` | **the practice exam question**: print all, mutate + restore a map |

<details><summary>Check yourself: how many strings does <code>bitStrings(n)</code> return, and why?</summary>

2ⁿ: each of the n positions is an independent choice between two characters.
</details>

<details><summary>Check yourself: in <code>subsetSum</code>, why can you return as soon as one call is true?</summary>

The question is only "does one exist?", so the first success is enough. Exploring the rest would just waste time (possibly 2ᴺ calls).
</details>

---

**Next:** [Lesson 7: Graphs →](07-graphs.md)
