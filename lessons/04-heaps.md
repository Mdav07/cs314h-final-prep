# Lesson 4: Heaps and Priority Queues

> **Exercises:** `src/MinHeap.java`, then `src/HeapApplications.java` · **Run:** `./test.sh MinHeap` · **Time:** ~1.75 h
> **Previous:** [← Lesson 3: BSTs](03-bst.md) · **Next:** [Lesson 5: Hash tables →](05-hash-tables.md)

---

## The problem: a priority queue

A queue where the **most important** item comes out first, not the oldest (an emergency room, a task scheduler). You need: add anything, and get or remove the smallest, fast.

| Backing structure | add | remove smallest |
|---|---|---|
| unsorted list | O(1) | O(N): search for it |
| sorted list | O(N): find the spot | O(1) |
| BST | O(log N) average, O(N) worst | same |
| **heap** | **O(log N)** | **O(log N)** |

## The idea: two rules

1. **Shape:** a **complete** binary tree. Every level is full except the last, which fills from the left.
2. **Order (min heap):** every parent is **≤ its children**. A max heap flips this.

So the smallest value is always at the root. Nothing is promised about left vs right, or siblings, or cousins: **a heap is not a BST.**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    A(("3")) --> B(("7"))
    A --> C(("4"))
    B --> D(("15"))
    B --> E(("10"))
    C --> F(("8"))
    C --> G(("21"))
    D --> H(("30"))
    D --> I(("17"))
    classDef root fill:#ffd166,stroke:#b8860b,color:#000
    class A root
```

(The example from lecture. 4 is less than 7, yet 4 isn't on 7's side. That's fine.)

---

## Stored in an array, no nodes

Because the tree is complete, number the nodes level by level and they fit in an array with **no gaps**. Lecture leaves index 0 unused so the math is clean:

```
index:   0    1    2    3    4    5    6    7    8    9
       [ - |  3 |  7 |  4 | 15 | 10 |  8 | 21 | 30 | 17 ]
               │    └──┬─┘
               │    children of index 1 are 2 and 3
               └──── root
```

| From index `i` | Formula (index 0 unused) | Formula (index 0 used) |
|---|---|---|
| left child | `2i` | `2i + 1` |
| right child | `2i + 1` | `2i + 2` |
| parent | `i / 2` (integer division) | `(i − 1) / 2` |

Check: 15 is at index 4, so its children are at 8 and 9 (30 and 17), and its parent is at 4 / 2 = 2 (7). ✓

**Why an array?** No node objects or pointers, and you can go **from a child up to its parent** with one division (linked nodes can't do that without an extra pointer).

### The ternary version (the practice exam's question)

Three children per node, index 0 unused: children of `i` are `3(i−1)+2`, `3(i−1)+3`, `3(i−1)+4`; parent is `(i − 2) / 3 + 1`.

```
              45 [1]
     ┌─────────┼──────────┐
  36 [2]     32 [3]     20 [4]
  ┌──┼──┐    ┌──┐
 18 30 12   24 15
 [5][6][7]  [8][9]        parent of 9 = (9 − 2) / 3 + 1 = 3 ✓
```

---

## add: "bubble up" / percolate up — O(log N)

1. Put the new value in the **next open spot** (index `size + 1`). The shape stays complete.
2. While it's smaller than its parent, move it up.

Lecture example: add **5** to `[3, 7, 4, 15, 10, 8, 21, 30, 17, 12]`.

| Step | 5 is at | Parent | Compare | Array (indices 1–11) |
|---|---|---|---|---|
| place | 11 | 11/2 = 5 → **10** | 5 < 10: swap | 3 7 4 15 10 8 21 30 17 12 **5** |
| up | 5 | 5/2 = 2 → **7** | 5 < 7: swap | 3 7 4 15 **5** 8 21 30 17 12 10 |
| up | 2 | 2/2 = 1 → **3** | 5 > 3: stop | 3 **5** 4 15 7 8 21 30 17 12 10 |

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    A(("3")) --> B(("5"))
    A --> C(("4"))
    B --> D(("15"))
    B --> E(("7"))
    C --> F(("8"))
    C --> G(("21"))
    D --> H(("30"))
    D --> I(("17"))
    E --> J(("12"))
    E --> K(("10"))
    classDef hot fill:#ffd166,stroke:#b8860b,color:#000
    class B,E,K hot
```

(Yellow = the path 5 traveled up.) The tree's height is log N, so at most log N swaps.

```java
size++;
int child = size;
while (child > 1 && val.compareTo(con[child / 2]) < 0) {
    con[child] = con[child / 2];    // slide the parent down into the hole
    child = child / 2;
}
con[child] = val;                    // drop val in once, at the end
```

If the array is full, double it first and copy indices 1..size. A generic array is created as `(E[]) new Comparable[n]`.

---

## remove: "bubble down" / percolate down — O(log N)

1. Save the root (the answer).
2. Move the **last** element into the root (the shape stays complete), and shrink `size`.
3. While it's bigger than its **smaller** child, swap with that child.

Lecture example: remove from `[3, 5, 4, 15, 7, 8, 21, 30, 17, 12, 10]`.

| Step | 10 is at | Children | Smaller child | Array (indices 1–10) |
|---|---|---|---|---|
| move last to root | 1 | 5 (idx 2), 4 (idx 3) | 4 < 10: swap | **10** 5 4 15 7 8 21 30 17 12 |
| down | 3 | 8 (idx 6), 21 (idx 7) | 8 < 10: swap | 4 5 **10** 15 7 8 21 30 17 12 |
| down | 6 | idx 12, 13 don't exist | stop | 4 5 8 15 7 **10** 21 30 17 12 |

Returns **3**. Why the **smaller** child? It becomes the parent of the other one, so it has to be the smaller of the two.

Watch for a node with a **left child but no right child**: check `2i + 1 <= size` before looking at the right child.

---

## Building a heap from N values: O(N), not O(N log N)

N adds cost O(N log N). Instead, copy everything into the array, then percolate **down** from the last parent (`size / 2`) back to the root.

Why is that O(N)? Most nodes are near the bottom and can't move far:

```
level        nodes    farthest each can move down    work
root           1             3                         3
level 1        2             2                         4
level 2        4             1                         4
leaves         8             0                         0
                                                total  11  < N = 15
```

Half the nodes are leaves and don't move at all. **Heapsort** = build a heap, then remove N times: O(N log N).

---

## Using a heap: `java.util.PriorityQueue`

```java
PriorityQueue<Integer> minHeap = new PriorityQueue<>();
PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
// add O(log N), remove/poll O(log N), peek O(1), contains O(N)
```

It's **not a fair queue**: two items with equal priority can come out in either order. (That matters in Huffman coding, Lesson 8.)

### Running median with two heaps (exercise 4f, from discussion)

Keep the smaller half in a **max** heap and the larger half in a **min** heap; the median sits at the tops.

```
              lower (max heap)   |   upper (min heap)
                 ... 2  3  [4]   |   [5]  7  9 ...
                            ↑          ↑
                   biggest of the   smallest of the
                    small half        big half
```

Trace on `[1, 5, 3, 7, 9, 2, 4]`:

| Read | lower (max heap) | upper (min heap) | Median |
|---|---|---|---|
| 1 | 1 | | 1 |
| 5 | 1 | 5 | (1 + 5) / 2 = 3 |
| 3 | 3, 1 | 5 | 3 (3 went to upper, then moved down to keep sizes even) |
| 7 | 3, 1 | 5, 7 | (3 + 5) / 2 = 4 |
| 9 | 5, 3, 1 | 7, 9 | 5 |
| 2 | 3, 2, 1 | 5, 7, 9 | (3 + 5) / 2 = 4 |
| 4 | 4, 3, 2, 1 | 5, 7, 9 | 4 |

Each step is O(log N), so N numbers cost O(N log N). Re-sorting after every number would be O(N² log N).

### Top k with a min heap (exercise 4e)

To keep the **k largest**, use a **min** heap of size k: its root is the weakest of the current top k, so it's the one to kick out when something bigger arrives. O(N log k).

---

## Cost and tradeoffs

| Operation | Heap | Sorted array | BST (balanced) |
|---|---|---|---|
| peek min | **O(1)** | O(1) | O(log N) |
| add | **O(log N)** | O(N) | O(log N) |
| remove min | **O(log N)** | O(1) or O(N) | O(log N) |
| contains(x) | O(N) | O(log N) | O(log N) |
| sorted iteration | O(N log N) | O(N) | O(N) |
| memory | one array | one array | a node per element |

**Use a heap** when you repeatedly need the smallest (or largest) item and new items keep arriving. **Don't** use one for searching.

---

## Traps

- Using the wrong parent/child formula for 0-based vs 1-based arrays.
- Percolating down by swapping with the **left** child instead of the **smaller** child.
- Forgetting the "only a left child" case.
- After moving the last element to the root, forgetting to null its old slot and decrement `size`.
- Equal values: stop bubbling when the parent is **≤** (min heap), or you'll do pointless swaps.

---

## Exercises

| # | File | Method | Practices |
|---|---|---|---|
| 4a | `MinHeap` | `peek` | where the minimum lives |
| 4b | `MinHeap` | `add` | percolate up, resizing |
| 4c | `MinHeap` | `remove` | percolate down, smaller child |
| 4d | `MinHeap` | `heapify` | challenge: O(N) build |
| 4e | `HeapApplications` | `kLargest` | a size-k min heap |
| 4f | `HeapApplications` | `runningMedians` | two heaps |

### Then on paper: the practice exam question
**Ternary max heap `add`** (*Graphs and Heaps Questions*, problem 2). Same as 4b, but with the ternary parent formula and `>` instead of `<`.

<details><summary>Check yourself: is [1, 3, 2, 7, 4, 2] (index 0 unused) a valid min heap?</summary>

Check every parent against its children: 1 ≤ 3, 2; 3 ≤ 7, 4; 2 ≤ 2. **Yes.** Duplicates are allowed.
</details>

<details><summary>Check yourself: where is the largest value in a min heap?</summary>

In some **leaf**: anything with a child is ≤ that child. Finding it means checking the leaves, which are about N/2 of the nodes, so it's O(N).
</details>

---

**Next:** [Lesson 5: Hash tables →](05-hash-tables.md)
