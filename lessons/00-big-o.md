# Lesson 0: Algorithm Analysis (Big-O)

> **Time:** ~45 min · **No exercise file:** the practice problems are at the bottom of this page
> **Next:** [Lesson 1: Linked lists →](01-linked-lists.md)

Every other lesson ends with a cost table, and the exam has a runtime question, so start here.

---

## The idea

We don't time code with a stopwatch: that depends on the computer. We count **how the number of steps grows as the input grows**, then keep only the part that dominates.

```
T(N) = 17N³ + 3N² + 5
         ↑
   this term wins once N is big, and constants don't change the shape
   → O(N³)
```

## How fast each one grows

| N | log N | N | N log N | N² | 2ᴺ |
|---|---|---|---|---|---|
| 10 | 3 | 10 | 33 | 100 | 1,024 |
| 1,000 | 10 | 1,000 | ~10,000 | 1,000,000 | a 302-digit number |
| 1,000,000 | 20 | 1,000,000 | ~20,000,000 | 10¹² | forget it |

```
Fastest  O(1) < O(log N) < O(√N) < O(N) < O(N log N) < O(N²) < O(N³) < O(2ᴺ) < O(N!)  Slowest
         ─────────── fine ───────────────────────────  ─ slows down ─   ── unusable for big N ──
```

---

## Reading code

### Pattern 1: one loop → O(N)
```java
for (int i = 0; i < n; i++) {   // runs n times
    sum += i;                   // O(1) each
}
```

### Pattern 2: nested loops multiply → O(N²)
```java
for (int r = 0; r < n; r++)        // n times
    for (int c = 0; c < n; c++)    //   × n times
        mat[r][c] *= 2;            //   = n² steps
```
**Careful what N means.** If N is the side length, that's O(N²). If N is the *number of cells*, it's O(N).

### Pattern 3: loops in a row add → keep the bigger one
```java
for (...n...) { }          // O(N)
for (...n...) for (...n...) { }   // O(N²)
                            // total O(N + N²) = O(N²)
```

### Pattern 4: halving or doubling → O(log N)
```java
while (n > 0) {
    n = n / 2;    // 1000 → 500 → 250 → ... → 1 → 0: about log₂(1000) ≈ 10 steps
}
```

### Pattern 5: fixed number of steps → O(1)
```java
for (int r = row - 1; r <= row + 1; r++)      // always 3
    for (int c = col - 1; c <= col + 1; c++)  // always 3 → 9 steps no matter how big the grid is
```

### Pattern 6: calling a method inside a loop
```java
for (int i = 0; i < data.length; i++)
    total += countDups(data[i], data);   // countDups is O(N)
```
N iterations × O(N) each = **O(N²)**.

### The trick question from discussion
```java
for (int i = 1; i < n; i++)
    for (int j = i; j < n; j *= 2) { }
```
It looks like O(N log N), but the inner loop starts at `i`, so it only doubles from `i` up to `n`. Inner-loop counts for n = 16:

```
i =  1  ████   4   (1, 2, 4, 8)
i =  2  ███    3   (2, 4, 8)
i =  3  ███    3   (3, 6, 12)
i =  4  ██     2
i =  5  ██     2
i =  6  ██     2
i =  7  ██     2
i =  8  █      1
 ...    █      1   (every i from 8 to 15 runs once)
i = 15  █      1
                ── total 26 ≈ 1.6 × n
```
Half the values of `i` run the inner loop just once. The total is about 1.44n, so the tight answer is **O(N)**. (O(N log N) is still a true upper bound, but it isn't tight.)

---

## Recursion costs

| Code | Cost | Why |
|---|---|---|
| Tree traversal (pre/in/post/level) | O(N) | each node visited once |
| BST add / contains / remove | O(h) | walks one root-to-leaf path |
| Recursive method that calls itself on `n/2` once | O(log N) | halving |
| Backtracking with b choices, depth d | O(bᵈ) | the decision tree has bᵈ leaves |
| All subsets of N items | O(2ᴺ) | each item: in or out |
| All orderings of N items | O(N!) | N choices, then N−1, ... |

## Best, worst, average, amortized

- **Worst case** is what Big-O usually describes: a BST lookup is O(N) worst case (sorted input), O(log N) on average.
- **Amortized** means averaged over many operations. `ArrayList.add` copies everything when it resizes, which is O(N), but it doubles each time, so resizes are rare: **O(1) amortized**.

```
adds:     1  2  3  4  5  6  7  8  9 ...
cost:     1  1  1  1  5  1  1  1  9 ...    (5 = copy 4 + add 1, 9 = copy 8 + add 1)
                      ↑           ↑         copies happen at 4, 8, 16, 32 ... → total work ≈ 3N
```
If it grew by a **fixed amount** (say +10) instead of doubling, there'd be N/10 copies of growing size: O(N²) total, O(N) per add.

## The formal definition (for "which of these are true" questions)

**T(N) is O(F(N))** if there are constants c > 0 and N₀ so that **T(N) ≤ c·F(N) for every N ≥ N₀**.

Big-O is an **upper bound**, so `T(N) = 3N + 4` is:
- O(N)? **Yes** (c = 4, N₀ = 4: 3N + 4 ≤ 4N once N ≥ 4)
- O(N²)? **Yes** (a looser upper bound is still an upper bound)
- O(√N)? **No** (3N outgrows c·√N for any c)

---

## Estimating new runtimes: set up a ratio

```
new time = old time × F(new N) / F(old N)
```

### Two-variable tables (the practice exam's question)
Change **one variable at a time** from a cell you know:

```
                E = 1,000   2,000   4,000   8,000
V = 1,000          1        1.41      2      2.82     → across: E × 4 gives time × 2  → √E
V = 2,000          2        2.82      4      5.65
V = 4,000          4        5.65      8     11.31
       ↓ down: V × 2 gives time × 2 → V
                                                        → Θ(V·√E)
```

---

## Exact T(N) and other midterm-style questions

These came up on the midterm and will again: runtime questions on the final use the same rules.

### Counting exact T(N) (lecture's rules)

| Piece of code | Counts |
|---|---|
| a statement, assignment or `return` | 1 |
| a loop's initialization (`int i = 0`) | 1 |
| a loop's test (`i < n`) | number of passes **+ 1** (the last test fails) |
| a loop's update (`i++`) | number of passes |
| an `if` test | **every time it's reached**, even when it's false |
| the body of an `if` | only the times the test is true |

```java
int t = 0;                          // 1
for (int i = 0; i < n; i++) {       // 1 + (n + 1) + n
    if (i % 3 == 0) {               // n       ← tested on EVERY pass
        t += i;                     // n / 3   ← runs only when the test passes
    }
}
return t;                           // 1
```

T(N) = 1 + 1 + (N + 1) + N + N + N/3 + 1 = **10N/3 + 4** (N a multiple of 3). The usual mistake is counting the `if` test N/3 times instead of N.

### When the inner loop depends on the outer one: add, don't multiply

```java
for (int size = n; size >= 1; size /= 2) {   // about log N passes...
    for (int j = 0; j < size; j++) {         // ...but the inner loop shrinks: n, n/2, n/4, ...
        count++;
    }
}
```

n + n/2 + n/4 + ... + 1 < 2n, so this is **O(N)**, not O(N log N). The same goes for `for (i = 1; i <= n; i *= 2)` with an inner `for (j < i)`: 1 + 2 + 4 + ... + n < 2n, **O(N)**. Only when the inner loop always runs to n is it O(N log N).

### "How many pairs (c, N₀) make it true?" Only two possible answers

T(N) = 4N² + 2N + 9:

| Claim | Pairs | Why |
|---|---|---|
| O(N) | **0** | 4N² outgrows c·N for every c |
| O(N²) | **infinitely many** | c = 5, N₀ = 5 works, and then any bigger c or N₀ works too |
| O(N³) | **infinitely many** | |

It's never 1: as soon as one pair works, every larger pair does.

### String `+=` copies the whole string

`s += "x"` builds a new String and copies all of `s`: O(length of s).

| Snippet (`n` is a parameter) | Big-O | Why |
|---|---|---|
| `for (i < n) { String line = "#" + i; }` | O(N) | N concatenations of short strings |
| `for (i < n) { s += "x"; }` | **O(N²)** | copies 1 + 2 + ... + N characters |
| `for (i < n) for (j < n) { s += "x"; }` | **O(N⁴)** | N² appends; the string grows to N² |

When asked to write a snippet with a given Big-O: **make `n` a parameter** (a hard-coded 3-element array makes N a constant, so everything is O(1)), and say where the cost comes from.

### ArrayList costs in best/worst-case questions

| Operation | Cost |
|---|---|
| `get(i)`, `set(i, x)` | O(1) |
| `add(x)` at the end | O(1) amortized |
| `add(i, x)`, `remove(i)` | **O(N − i)**: everything after `i` shifts |

```java
for (int i = list.size() - 1; i >= 0; i--) {   // remove every value over 100, back to front
    if (list.get(i) > 100) {
        list.remove(i);
    }
}
```

- **Best O(N):** nothing over 100, or all of them at the end (removing the last element shifts nothing).
- **Worst O(N²):** the big values fill the first half, small ones the second: N/2 removes, each shifting N/2 elements.

### Two "explain why" answers to know

- **`a[i]` is O(1)** because the address is computed, not searched for: start address + i × (size of one element). One multiply and one add, whatever `i` is.
- **`new int[N]` is O(N)**: Java fills every slot with a default value (0, false or null).

---

## Practice (click to reveal)

<details><summary>1. O(N²) takes 3 s for N = 10,000. How long for 30,000?</summary>

3 × (30,000 / 10,000)² = 3 × 9 = **27 s**
</details>

<details><summary>2. O(N!) takes 1 s for N = 99. N = 101? (old exam question)</summary>

101! / 99! = 101 × 100, so **10,100 s**
</details>

<details><summary>3. O(N log N) takes 10 s for N = 1 million. N = 4 million?</summary>

10 × 4 × (log₂ 4M / log₂ 1M) = 40 × (22 / 20) = **44 s**
</details>

<details><summary>4. "Replace zeros": solution 1 scans everything to the right of each 0 for the max. Solution 2 walks right-to-left keeping a running max. Orders?</summary>

Solution 1: up to N steps for each of N elements, **O(N²)**. Solution 2: one pass, **O(N)**. Same output; walking backwards lets you reuse work.
</details>

<details><summary>5. T(N) = 3N + 4. Which are true: O(N^½), O(N), O(N²)?</summary>

**O(N) and O(N²)**, so "two of the previous statements". Not O(√N).
</details>

<details><summary>6. In the runtime table above: estimate V = 64,000 and E = 4,000.</summary>

At E = 4,000, V = 32,000 takes 64 s (doubling down the column). Doubling V once more: **128 s**.
</details>

<details><summary>7. What's the Big-O of <code>while (n &gt; 1) { n = n / 3; }</code>?</summary>

**O(log N)**. The base of the log doesn't matter in Big-O: log₃ N = log₂ N / log₂ 3, a constant factor.
</details>

<details><summary>8. Exact T(N), n even: <code>int t = 0; for (int i = 0; i &lt; n; i += 2) { t++; } return t;</code></summary>

1 (t = 0) + 1 (init) + (n/2 + 1) (tests) + n/2 (updates) + n/2 (body) + 1 (return) = **3N/2 + 4**
</details>

<details><summary>9. <code>for (i = 1; i &lt;= n; i *= 2) for (j = 0; j &lt; n; j++)</code>, then the same with <code>j &lt; i</code>. Orders?</summary>

First: log N passes × N each = **O(N log N)**. Second: 1 + 2 + 4 + ... + n &lt; 2n = **O(N)**.
</details>

<details><summary>10. T(N) = 3N + 5 log N. How many (c, N₀) pairs show O(log N)? O(N)? O(N log N)?</summary>

**0**, **infinitely many**, **infinitely many**.
</details>

<details><summary>11. <code>for (int i = 0; i &lt; list.size(); i++) { if (list.get(i) == 0) { list.remove(i); i--; } }</code> on an ArrayList. Best and worst case?</summary>

Best **O(N)**: no zeros. Worst **O(N²)**: all zeros. Every pass removes index 0 and shifts everything left.
</details>

---

**Next:** [Lesson 1: Linked lists →](01-linked-lists.md)
