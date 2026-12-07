# CS 314H Final Prep: Data Structures

Practice for the CS 314H final: a study guide plus **~60 data-structure methods for you to write yourself**, each checked by JUnit tests. Built from the course lectures, the TA discussion decks, and the three practice-question PDFs.

## Quick start (5 minutes)

**1. You need Java 11 or newer (a JDK).** Check in a terminal:
```
javac -version
```
If that prints a version, you're set. If not, install the JDK from [adoptium.net](https://adoptium.net) (any version 11+), then open a new terminal.

**2. Get the code.**
```
git clone https://github.com/Mdav07/cs314h-final-prep.git
cd cs314h-final-prep
```
(No git? On the GitHub page click **Code → Download ZIP** and unzip it.)

**3. Run the tests.** Everything starts red; that's the point.

| | Mac / Linux | Windows (Command Prompt) | Windows (PowerShell) |
|---|---|---|---|
| Scoreboard for every topic | `./test.sh` | `test` | `.\test` |
| One topic, with why each test failed | `./test.sh IntList` | `test IntList` | `.\test IntList` |
| Run the reference solution instead | `./test.sh IntList --solutions` | `test IntList --solutions` | `.\test IntList --solutions` |

Or, on any system: `java Run.java IntList`. Topic names aren't case sensitive (`bst` works). Nothing else to install: JUnit is in `lib/`.

**4. Open the folder in VS Code** (File → Open Folder). With the "Extension Pack for Java" installed, the included `.vscode/settings.json` sets it up. To read this guide formatted, open `README.md` and press Cmd+Shift+V (Ctrl+Shift+V on Windows).

## What's in here

```
README.md      this study guide: how each structure works, tradeoff tables, exam traps, Big-O practice
src/           YOUR files: every method to write has the problem, examples and hints in a comment
test/          JUnit tests for each topic (don't edit)
solutions/     reference solutions: look only after your tests pass or you're truly stuck
test.sh/.bat   runners (they call Run.java)
```

| Order | Topic | File | Guide section |
|---|---|---|---|
| 1 | Linked lists | `src/IntList.java` | [1](#1-linked-lists--srcintlistjava) |
| 2 | Binary trees | `src/IntTree.java` | [2](#2-binary-trees--srcinttreejava) |
| 3 | Binary search trees | `src/BST.java` | [3](#3-binary-search-trees--srcbstjava) |
| 4 | Backtracking | `src/Backtracking.java` | [7](#7-recursive-backtracking--srcbacktrackingjava) |
| 5 | Graphs (BFS, DFS, paths, cycles, Dijkstra) | `src/Graph.java` | [8](#8-graphs--srcgraphjava) |
| 6 | Heaps | `src/MinHeap.java`, `src/HeapApplications.java` | [5](#5-heaps-and-priority-queues--srcminheapjava-srcheapapplicationsjava) |
| 7 | Hash tables | `src/ChainingHashSet.java`, `src/ProbingHashSet.java` | [6](#6-hash-tables--srcchaininghashsetjava-srcprobinghashsetjava) |
| 8 | Huffman coding | `src/Huffman.java` | [9](#9-huffman-coding--srchuffmanjava) |
| 9 | AVL trees | `src/AVLTree.java` | [4](#4-balanced-trees-avl-and-red-black--srcavltreejava) |

## What the final looks like

The practice PDFs show **handwritten Java with strict rules** ("no other classes", "no helper methods", "no new data structures") plus **short runtime analysis**. Of their 7 code questions:

| Topic | Practice questions | Exercise file |
|---|---|---|
| Recursive backtracking (incl. on graphs) | 4 (chores, n-hop, shortest cycle, longest path) | `Backtracking`, `Graph` |
| Linked lists | 1 (LinkedBigInteger) | `IntList` |
| Binary trees | 1 (rootsNotInSubtrees) | `IntTree` |
| Heaps | 1 (ternary heap add) | `MinHeap` |
| Hash tables | 1 (bucket iterator) | `ChainingHashSet` |
| Runtime table | 1 short answer | [Analysis](#0-algorithm-analysis) |

## How to work through a topic

1. Read the topic's section of this guide (5 to 10 minutes).
2. Open `src/<Topic>.java` and fill in each `// TODO`, one method at a time.
3. Run the topic's tests after each method. Ignore failures for methods you haven't written yet. A test that runs over 5 seconds fails (usually an infinite loop), and the failure points at the line in your code. `System.out.println` output shows up in the test output.
4. Only after you're green, or stuck for ~25 minutes, compare with `solutions/<Topic>.java`.
5. **The exam is on paper.** For each topic, rewrite one or two methods by hand without running them, then type them in to check.

## Studying as a group

- **Everyone writes their own code.** Keep your work on your own computer and don't push it back to this repo, so everyone always clones blank exercises.
- Good group format: everyone does the same topic for 45 minutes, then swap files and review each other's solutions. Reading someone else's linked-list code for bugs is exactly what the exam asks you to do with your own.
- Quiz each other with the [short-answer drill](#short-answer-drill) and the timing problems in [Analysis](#0-algorithm-analysis) (answers are hidden behind a click).
- Do the practice PDFs together, timed, on paper, **before** reading their solutions.

## Suggested plan (final is Saturday, Dec 12)

About 3 to 4 hours a day.

| Day | Work | Files |
|---|---|---|
| Day 1 | Big-O, linked lists, binary trees, BSTs | `IntList`, `IntTree`, `BST` |
| Day 2 | **Backtracking and graphs** (the biggest share of the exam) | `Backtracking`, `Graph` |
| Day 3 | Heaps, hash tables | `MinHeap`, `HeapApplications`, `ChainingHashSet`, `ProbingHashSet` |
| Day 4 | Huffman, AVL (shorter day) | `Huffman`, `AVLTree` |
| Day 5 | All three practice PDFs **on paper, timed**. Then redo any red topic from a blank method. | |
| Exam morning | Re-read the [big table](#the-big-tradeoff-table) and every **Traps** list | |

Short on time? Cut these first: `fromPreAndInOrder`, `heapify`, `kthSmallest`, `ProbingHashSet`, the AVL code (learn the rotation cases on paper instead), and `dijkstra` if it wasn't covered in your lecture.

Practice PDF problems to do on paper after each topic:
- After `IntList`: LinkedBigInteger `add(String)` (*LL, BST, and RB Questions and Solutions*, problem 1)
- After `IntTree`: `rootsNotInSubtrees` (same PDF, problem 2)
- After `Backtracking`: `moveChores` is exercise 6f here; do it in the file first
- After `Graph`: n-hop neighbors, shortest cycle, longest path (*Graphs and Heaps Questions*, problems 1, 3, 4)
- After `MinHeap`: ternary max heap `add` (same PDF, problem 2)
- After `ChainingHashSet`: the HIterator is exercise 5f here; it's the *Hash Tables Question* PDF

---

## The big tradeoff table

N = number of elements, h = tree height.

| Structure | Find / contains | Add | Remove | Ordered? | Main cost |
|---|---|---|---|---|---|
| ArrayList | `get(i)` **O(1)**, contains O(N) | end O(1) amortized, front/middle O(N) | end O(1), front/middle O(N) | by index | shifting; resize copies everything |
| Sorted array | binary search O(log N) | O(N) | O(N) | yes | every add/remove shifts |
| Singly linked list (first + last) | `get(i)` O(N), contains O(N) | front O(1), back O(1) *with last*, middle O(N) | front O(1), **back O(N)**, middle O(N) | by position | no random access; extra memory per node |
| Doubly linked list | same | same | back **O(1)** (has `prev`) | by position | two pointers per node |
| Stack / Queue | peek O(1) | O(1) | O(1) | LIFO / FIFO | only one end (or two) is reachable |
| BST (unbalanced) | O(h): log N average, **N worst** | O(h) | O(h) | **yes** (in-order) | sorted input makes a linked list |
| AVL / red-black | O(log N) **guaranteed** | O(log N) | O(log N) | yes | rotations, bookkeeping per node |
| Binary heap | min: O(1), any value: O(N) | O(log N) | remove-min O(log N) | only the top | can't search |
| Hash table | **O(1) average**, O(N) worst | O(1) average | O(1) average | **no** | needs a good `hashCode`; uses extra space; no order |

**Which one to pick**
- Need it **sorted** / min-max / range queries ("everything between 30 and 50")? A balanced BST (`TreeSet`, `TreeMap`).
- Only need **membership or key lookup**, fast? A hash table (`HashSet`, `HashMap`).
- Repeatedly need **the smallest / most urgent** item, and new items keep arriving? A heap (`PriorityQueue`).
- Need **index access**, mostly adding at the end? `ArrayList`.
- Lots of adding/removing **at the ends**, or through an iterator, and no indexing? A linked list or `ArrayDeque`.
- Must be **O(log N) in the worst case**, not just on average? A balanced tree, not a plain BST or a hash table.

---

## 0. Algorithm analysis

**Rules**
- Count the work as a function of N, then drop constants and lower-order terms: `T(N) = 17N³ + 3N² + 5` is O(N³).
- Loops in sequence **add**; nested loops **multiply**. But check what N is: scaling an N×N matrix is O(N²) if N is the side length, and O(N) if N is the number of cells.
- A loop that halves or doubles is O(log N). log₂(1000) ≈ 10, log₂(1,000,000) ≈ 20.
- A loop that runs a fixed number of times (like checking 9 neighbors) is O(1).
- Formal: T(N) is O(F(N)) if T(N) ≤ c·F(N) for all N ≥ N₀. Big-O is an **upper bound**, so `3N + 4` is O(N) **and** O(N²), but not O(√N).
- Recursion: a tree traversal visits each node once, O(N). A BST operation walks one path, O(h). Backtracking with b choices and depth d is O(bᵈ): exponential.
- Amortized: ArrayList add is O(N) on the add that triggers a resize, but doubling means O(1) on average over many adds. Growing by a **fixed amount** instead of a percentage would make adds O(N) on average.

**Timing problems: set up a ratio.** new time = old time × F(new N) / F(old N).

<details><summary>O(N²) takes 3 s for N = 10,000. How long for 30,000?</summary>3 × (30,000/10,000)² = 3 × 9 = <b>27 s</b></details>
<details><summary>O(N!) takes 1 s for N = 99. N = 101? (old exam question)</summary>101!/99! = 101 × 100 = <b>10,100 s</b></details>
<details><summary>O(N log N) takes 10 s for N = 1 million. N = 4 million?</summary>10 × 4 × (log₂ 4M / log₂ 1M) = 40 × (22/20) = <b>44 s</b></details>
<details><summary>What's the order? <code>for (i = 1; i &lt; n; i++) for (j = i; j &lt; n; j *= 2)</code> (discussion 10/16)</summary>The inner loop runs about log₂(n/i) times, not log n. Summed over i: n·log n − log(n!) ≈ n·log₂e ≈ 1.44n, which is <b>O(N)</b>. Most i are close to n, so their inner loop barely runs. If you answered O(N log N), that's a fine upper bound, but O(N) is the tight answer.</details>
<details><summary>A loop over the array calls countDups (O(N)) once per element. Order?</summary>N calls × O(N) each = <b>O(N²)</b></details>
<details><summary>Runtime table: doubling V doubles the time; quadrupling E doubles the time. Order?</summary>V contributes a factor of V; ×4 in E giving ×2 means √E. So <b>Θ(V√E)</b>. To estimate a new cell, change one variable at a time from a known cell.</details>

---

## 1. Linked lists → `src/IntList.java`

**How it works.** Nodes each hold data and `next`. The list keeps `first`, often `last`, and `size`. To change the list you rewire `next` pointers; nothing shifts.

**Implementation moves**
- Walk: `Node cur = first; while (cur != null) { ...; cur = cur.next; }`
- To remove or insert at a spot, you need the node **before** it. Loop on `cur.next != null` and look at `cur.next.data`.
- Save `next` before you overwrite a pointer, or you lose the rest of the list (reverse, interleave).

**Tradeoffs vs ArrayList.** LinkedList wins at the front (O(1) vs O(N) shift), never resizes, and removes through an iterator in O(1). It loses on `get(i)` (O(N) vs O(1)), memory (a node object per element), and cache locality. Removing the **last** node of a singly linked list is O(N) even with a `last` pointer, because you need the node before it. A doubly linked list fixes that.

**Traps**
- Did `first`, `last` and `size` all get updated? Check every case: **empty list, one node, at the front, at the back**.
- `cur != null` vs `cur.next != null`: off-by-one in which node you stop on.
- Generic data: compare with `.equals`, not `==`.
- LinkedBigInteger-style problems: digits stored backwards, carry continues past both inputs (999 + 1).

---

## 2. Binary trees → `src/IntTree.java`

**Terms.** Depth of a node = edges from the root. Height of a node = edges on the longest path down to a leaf. Height of the empty tree = -1, of a leaf = 0.
- **Full**: every node has 0 or 2 children.
- **Complete**: every level full except the last, which fills **left to right** (heap shape). Height = ⌊log₂ N⌋.
- **Perfect**: full and complete; height h has 2^(h+1) − 1 nodes.
- Smallest examples from discussion: full but not perfect, 5 nodes. Complete but not full, 2 nodes (root + left). Neither, 2 nodes (root + right).
- The tallest full tree with 11 nodes has height 5; in general (N − 1)/2.

**Traversals.** Pre (node, L, R), in (L, node, R), post (L, R, node): recursive. Level order: a queue (BFS).
**Rebuilding a tree:** preorder + inorder (or postorder + inorder) gives a unique tree. pre[0] is the root; its spot in the inorder splits left from right. Preorder + postorder alone isn't enough in general.

**The recipe.** A public method calls a private `helper(root)`. Base case `n == null`. Combine `helper(n.left)` and `helper(n.right)`. Every node is visited once, so it's O(N).

**Traps**
- Checking only parent vs immediate child for BST validity (2j), or for "value not in subtree" (`rootsNotInSubtrees` needs a second recursive helper: O(N²) worst case).
- Leaf test is `n.left == null && n.right == null`, not `n == null`.
- `ArrayDeque` throws on `null`. Use `LinkedList` if you enqueue nulls.

---

## 3. Binary search trees → `src/BST.java`

**Invariant.** Everything in the left subtree is smaller, everything in the right is larger, no duplicates (a set: `TreeSet`, `TreeMap`). In-order traversal comes out **sorted**.

**Implementation.** `x = change(x)`: `root = add(root, val)`; the helper returns the subtree's root, so the parent reattaches whatever comes back. No parent pointers needed.

**Remove: four cases**
1. Not found: nothing.
2. Leaf: parent points to null.
3. One child: parent points to that child (`return n.right` / `return n.left`).
4. Two children: copy in the **in-order predecessor** (max of the left subtree) or **successor** (min of the right), then remove that value from that subtree.

**Cost.** Every operation walks one root-to-leaf path: O(h). Random inserts give h ≈ log N with high probability. **Sorted inserts give h = N − 1, a linked list.** That's the whole reason balanced trees exist.

**Traps**
- Using `<` on generics instead of `compareTo`.
- In remove's two-child case, forgetting to delete the copied value from the subtree.
- Updating `size` on a duplicate add, or on a failed remove.

---

## 4. Balanced trees: AVL and red-black → `src/AVLTree.java`

**AVL.** Every node's balance factor (height(left) − height(right)) is in {−1, 0, +1}. After an insert, walk back up and update heights. The first node at ±2 is fixed with a rotation:

| Case | When | Fix |
|---|---|---|
| LL | +2, left child leans left | rotate right |
| RR | −2, right child leans right | rotate left |
| LR | +2, left child leans **right** | rotate left on the child, then right on the node |
| RL | −2, right child leans **left** | rotate right on the child, then left on the node |

Rotations keep the in-order sequence the same and take O(1). Height ≤ ~1.44 log₂ N.

**Red-black rules** (know these for "is this a valid RB tree?" questions):
1. Every node is red or black.
2. The root is black.
3. A red node has no red children (no two reds in a row).
4. Every path from a node down to a null has the same number of black nodes.
5. (Nulls count as black.)

Result: the longest path is at most 2× the shortest, so height ≤ 2 log₂(N + 1). New nodes go in red, then recolor/rotate to fix.

**Tradeoffs.** AVL is more strictly balanced: shorter, so **lookups are a bit faster**, but inserts/deletes do **more rotations**. Red-black is looser and needs fewer restructurings per update, so it's the library choice (`TreeMap`/`TreeSet` are red-black). Both are O(log N) worst case. Compared with a hash table: slower on average (log N vs 1) but **ordered** and with a guaranteed worst case.

---

## 5. Heaps and priority queues → `src/MinHeap.java`, `src/HeapApplications.java`

**Two rules.** (1) Complete binary tree shape. (2) Heap order: a min heap's parent ≤ children (a max heap is the reverse). Duplicates are fine. It is **not** a BST: siblings have no order.

**Array storage** (index 0 unused, as in lecture): children of `i` are `2i` and `2i + 1`; parent is `i / 2`.
- 0-indexed version: children `2i + 1`, `2i + 2`; parent `(i − 1) / 2`.
- d-ary, 1-indexed (the ternary practice question): children of `i` are `d(i − 1) + 2` through `d(i − 1) + d + 1`; parent is `(i − 2) / d + 1`.

**Operations**
- add: put it at `size + 1` and **percolate up** while smaller than its parent. O(log N).
- remove-min: take `con[1]`, move the last element to the root, **percolate down** by swapping with the **smaller** child. O(log N).
- peek O(1). Searching for an arbitrary value is O(N): heaps are not for searching.
- Build a heap from N items: N adds is O(N log N); bottom-up heapify is **O(N)**. Heapsort is O(N log N).

**Why an array?** The complete shape has no gaps, there's no node object or pointer overhead, and you can reach a **parent from a child** with `i / 2` (linked nodes can't do that cheaply).

**Priority queue choices** (lecture table): an ArrayList or LinkedList kept sorted is O(N) for one of add/remove; a BST is O(log N) average but O(N) worst; **a heap is O(log N) for both, guaranteed**. `java.util.PriorityQueue` is a heap and is **not fair**: equal priorities don't come out in arrival order.

**Traps**
- In percolate down, check that the right child exists (`2i + 1 <= size`) before comparing.
- Generic array: `(E[]) new Comparable[n]` when `E extends Comparable`. `new E[n]` won't compile, and `(E[]) new Object[n]` throws a ClassCastException at runtime in that case.
- Resize keeps index 0 empty and copies indices 1..size.

---

## 6. Hash tables → `src/ChainingHashSet.java`, `src/ProbingHashSet.java`

**Idea.** `index = |hashCode % capacity|`. Then add, contains and remove only look at one spot: **O(1) on average**.

**A good hash function** is deterministic (same input, same code), spreads values evenly, and gives similar inputs different codes. Adding up characters is bad: "ACT" and "CAT" collide. Java's `String.hashCode` weights each position by powers of 31. **If two objects are `equals`, they must have the same `hashCode`**: override both or neither.

**Collisions**

| | Chaining (closed addressing) | Open addressing (probing) |
|---|---|---|
| Where colliding items go | a list in that bucket | the next open slot in the array |
| Load factor | can exceed 1 | must stay < 1 (keep it low, e.g. 0.5) |
| Remove | remove from the bucket's list | leave a **BLANK tombstone**; null would break later searches |
| Weakness | extra list objects/memory | **clustering**: runs of full slots make probes long |

Linear probing steps 1, 2, 3, ... and clusters. Quadratic probing steps 1, 4, 9, ... (lecture: 1, 2, 4, 8, ...) and spreads collisions out.

**Load factor** = N / capacity. Java resizes past **0.75**. Resizing doubles the capacity and **rehashes every element**, because each index depends on the capacity. That resize is O(N), but it's rare, so adds stay O(1) amortized.

**Worst case** is O(N): a bad hash function puts everything in one bucket. Iterating visits every bucket: O(N + capacity), in no particular order.

**Traps**
- Negative hash codes: `-7 % 10 == -7`. Use `Math.abs(hash % capacity)`. `Math.abs(hash) % capacity` breaks on `Integer.MIN_VALUE`.
- Probing `add` must check for a duplicate **past** a BLANK before reusing the BLANK slot.
- The iterator exam question requires an O(1) `hasNext`: count the elements remaining instead of searching for the next bucket.

**Lecture warm-up (sort 10 million unique 7-digit numbers in about 1 MB).** A count array where each count is 0 or 1 is just a bit vector: bit k is on if k appears. That takes 10⁷ bits ≈ 1.25 MB, so do two passes (low half of the numbers, then high half). Then read the bits in order. It's O(N), and there are no comparisons.

---

## 7. Recursive backtracking → `src/Backtracking.java`

```java
void explore(state) {
    if (done) { record / print / return; }
    for (each choice) {
        if (legal) {
            choose;            // mutate the state
            explore(state);
            unchoose;          // put it back EXACTLY
        }
    }
}
```

- **Count** solutions: return 1 at the base case and add up the recursive calls.
- **Best** solution (shortest cycle, longest path): return a value from each call and keep the min/max. Use a sentinel like `INFINITY` or `-1` for "no path".
- **Any** solution (subset sum): `return true` the moment a call succeeds.
- **Print all** (chores): print at the base case and keep going.

New strings and ints per call (`soFar + "0"`, `index + 1`) undo themselves. A shared `Map`, `Set`, `List`, array or graph mark must be undone by hand. The chore question says the chart "must be returned to its original state", which is what they're testing.

**Cost.** Exponential: 2ᴺ subsets, N! permutations. Pruning (skipping illegal choices early) is what makes it usable.

---

## 8. Graphs → `src/Graph.java`

**Representations**

| | Adjacency list (your class) | Adjacency matrix |
|---|---|---|
| Space | O(V + E) | O(V²) |
| "Is there an edge u→v?" | O(degree of u) | **O(1)** |
| Visit all neighbors of u | O(degree of u) | O(V) |
| Best for | **sparse** graphs (most real ones) | dense graphs |

**Traversals.** Both are O(V + E).
- **BFS** uses a queue and goes level by level. The first time it reaches a vertex is the **fewest-edges** path. Mark vertices when you enqueue them.
- **DFS** uses recursion or a stack: go deep, back up. Good for reachability, cycle detection, and as the frame for backtracking.

**Shortest paths**
- Unweighted: BFS, O(V + E).
- Weighted with non-negative costs: **Dijkstra**, using a priority queue of (vertex, cost so far). Always expand the cheapest unfinished vertex. O(E log V). Fewest edges isn't always cheapest (see the test).
- Negative weights break Dijkstra.

**Marking: the decision that matters.**
- Visit each vertex once (traversal, reachability): mark and **never unmark**. O(V + E).
- Explore every **simple path** (count paths, longest path, n-hop, shortest cycle on your practice exam): mark on entry, **unmark on exit**. Exponential.
- Directed cycle detection: three states, unvisited / on the current path / finished. "Already visited" alone is wrong (a diamond A→B→D, A→C→D has no cycle).

---

## 9. Huffman coding → `src/Huffman.java`

**Goal.** Give frequent characters short codes and rare ones long codes, so each code is a prefix of no other (it decodes unambiguously). A coding tree with characters **only in the leaves** guarantees that; left = 0, right = 1.

**Algorithm**
1. Count frequencies (one pass over the file).
2. One leaf per character into a priority queue, keyed by frequency.
3. While 2+ trees remain: remove the two smallest, join them under a new node with the summed frequency, put it back.
4. Read codes off the tree; encode in a second pass.
5. Write a **header** so the receiver can rebuild the tree: the frequency counts, or the **flattened tree** (preorder: `0` internal, `1` + 8 bits per leaf).
6. Add a **pseudo-EOF** character (count 1). Files are written in whole bytes, so padding bits at the end would otherwise decode as garbage.

**Facts.** Huffman is optimal among prefix codes for the given frequencies. "HAPPY HIP HOP" takes 104 bits in ASCII, 39 with a fixed 3-bit code, and **34** with Huffman. Ties in the priority queue can produce different trees with the same total length. Compression **can make small files bigger** (header overhead), and it barely helps when every character is about equally common.

---

## Short-answer drill

<details><summary>Why keep a tail pointer in a linked-list queue?</summary>Enqueue adds at the back. Without <code>last</code> you walk the whole list first: O(N) instead of O(1).</details>
<details><summary>Worst-case push on an array-backed stack? How do you make it O(1)?</summary>O(N) on the push that triggers a resize (copying everything); amortized O(1). Use linked nodes for a true O(1) worst case.</details>
<details><summary>Why is a heap a bad choice for <code>contains</code>?</summary>The heap order only relates parents to children, not siblings or cousins, so there's no way to skip subtrees: O(N).</details>
<details><summary>When would you use a TreeMap over a HashMap?</summary>When you need keys in sorted order, the min/max, a range query, or guaranteed O(log N) worst case instead of O(1) average and O(N) worst.</details>
<details><summary>Why rehash on resize instead of copying buckets over?</summary>The index is <code>hash % capacity</code>; change the capacity and most elements belong in a different bucket.</details>
<details><summary>Why tombstones in open addressing?</summary>A search stops at null. Setting a removed slot to null cuts off every element that probed past it, so <code>contains</code> would wrongly say false.</details>
<details><summary>What's the worst case for a BST and what input causes it?</summary>Sorted (or reverse-sorted) inserts give a tree of height N − 1, so every operation is O(N).</details>
<details><summary>AVL or red-black for a read-heavy workload? Write-heavy?</summary>Read-heavy: AVL (shorter tree). Write-heavy: red-black (fewer rotations per update).</details>
<details><summary>BFS or DFS for fewest edges between two vertices?</summary>BFS. It reaches vertices in order of distance; DFS can find a long path first.</details>
<details><summary>Why does <code>java.util.PriorityQueue</code> "not fair" matter for Huffman?</summary>Tied frequencies can come out in any order, so two programs can build different (equally good) trees. The encoder and decoder must use the same tree, which is why the header holds the tree or the counts.</details>

---

## What isn't covered here

The course also covered encapsulation, inheritance, polymorphism and generics, which have their own practice PDFs (*InheritanceAndPolymorphismPractice*, *InheritanceAndPolymorphismClassQuestions*). The final is probably cumulative, so do those too.
