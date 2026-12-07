# Lesson 12: Review and Exam-Day Cheat Sheet

> **Time:** ~1 h (plus the practice PDFs) · **Previous:** [← Lesson 11: Midterm topics](11-midterm-topics.md) · **Back to:** [README](../README.md)

Read this the night before and the morning of the exam.

---

## Which data structure? (decision chart)

```mermaid
flowchart TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    Q1{"Need sorted order, min/max,<br/>or 'everything between a and b'?"}
    Q1 -->|yes| T["Balanced BST<br/>TreeSet / TreeMap<br/>O(log N) everything"]
    Q1 -->|no| Q2{"Keep needing the smallest /<br/>most urgent, with new items arriving?"}
    Q2 -->|yes| H["Heap<br/>PriorityQueue<br/>add / remove O(log N), peek O(1)"]
    Q2 -->|no| Q3{"Look things up by key,<br/>or check membership?"}
    Q3 -->|yes| HS["Hash table<br/>HashMap / HashSet<br/>O(1) average"]
    Q3 -->|no| Q4{"Need get(i) by index?"}
    Q4 -->|yes| AL["ArrayList<br/>get O(1), add at end O(1) amortized"]
    Q4 -->|no| Q5{"Only add/remove at the ends?"}
    Q5 -->|"last in, first out"| ST["Stack"]
    Q5 -->|"first in, first out"| QU["Queue"]
    Q5 -->|"no: middle, via iterator"| LL["LinkedList"]
```

---

## The big tradeoff table

N = number of elements, h = tree height.

| Structure | Find / contains | Add | Remove | Ordered? | Weakness |
|---|---|---|---|---|---|
| ArrayList | `get(i)` **O(1)**, contains O(N) | end O(1) amortized, front/middle O(N) | end O(1), front/middle O(N) | by index | shifting; resize copies everything |
| Sorted array | binary search O(log N) | O(N) | O(N) | yes | every change shifts |
| Singly linked list | O(N) | front O(1), back O(1) with `last` | front O(1), **back O(N)** | by position | no random access |
| Doubly linked list | O(N) | ends O(1) | ends **O(1)** | by position | 2 pointers per node |
| Stack / Queue | peek O(1) | O(1) | O(1) | LIFO / FIFO | only the ends |
| BST | O(h): log N avg, **N worst** | O(h) | O(h) | **yes** | sorted input → chain |
| AVL / red-black | **O(log N) worst** | O(log N) | O(log N) | yes | bookkeeping, rotations |
| Heap | min O(1), any value O(N) | O(log N) | remove-min O(log N) | top only | can't search |
| Hash table | **O(1) average**, O(N) worst | O(1) avg | O(1) avg | **no** | needs good `hashCode`; no order |

## Algorithms

| Algorithm | Cost | Notes |
|---|---|---|
| Tree traversal (pre/in/post/level) | O(N) | inorder of a BST is sorted |
| BFS / DFS | O(V + E) | BFS = fewest edges; mark once |
| Dijkstra | O(E log V) | non-negative costs; priority queue |
| Backtracking | O(bᵈ) | 2ᴺ subsets, N! permutations |
| Heapsort | O(N log N) | build heap O(N) + N removes |
| Build a heap bottom-up | O(N) | vs N adds = O(N log N) |
| Huffman tree | O(N log N) for N distinct chars | two passes over the file |
| Hash table resize | O(N), rare | amortized O(1) per add |

## Formulas to memorize

| What | Formula |
|---|---|
| Heap, index 0 unused | children `2i`, `2i+1`; parent `i/2` |
| Heap, index 0 used | children `2i+1`, `2i+2`; parent `(i−1)/2` |
| d-ary heap, index 0 unused | children `d(i−1)+2 … d(i−1)+d+1`; parent `(i−2)/d + 1` |
| Hash index | `Math.abs(hashCode % capacity)` |
| Load factor | elements / capacity (Java resizes past 0.75) |
| AVL balance factor | height(left) − height(right) ∈ {−1, 0, +1} |
| Perfect tree of height h | 2^(h+1) − 1 nodes |
| Complete tree with N nodes | height ⌊log₂ N⌋ |
| Runtime estimate | new time = old time × F(new N) / F(old N) |

---

## Every trap in one list

**Linked lists:** update `first`, `last` and `size` · empty / one node / front / back · save `next` before rewiring · removing needs the node **before** · repeated matches: don't advance after a removal.

**Trees:** base case `n == null` · leaf = both children null · empty height is −1 · BST check needs a min/max range, not parent vs child · `ArrayDeque` can't hold null.

**BSTs:** `compareTo`, not `<` · reattach with `n.left = add(n.left, …)` · two-child remove: copy the predecessor, then **remove it** · don't change size on duplicates.

**Heaps:** right formula for 0- vs 1-based · swap with the **smaller** child · the "only a left child" case · resize keeps index 0 empty · `(E[]) new Comparable[n]`.

**Hash tables:** negative hash codes · rehash on resize · tombstones, not null · check for a duplicate past a BLANK · `.equals`, not `==` · iterator `hasNext` must be O(1).

**Backtracking:** undo every change to shared state · add a **copy** of a shared list · put the removed item back **after** the loop.

**Graphs:** `clearAll()` first · mark when **enqueued** in BFS · unmark in path problems, never in traversals · "already visited" ≠ cycle · Dijkstra: skip vertices already done.

**Tree drills:** structure changes need `x = change(x)` · trim drops whole subtrees · balance and heap checks in **one** pass · iterators use a stack, not a copy.

**OOP:** the compiler picks the signature from static types; the object's class picks the version · casts never change the object · `equals(Object)`, not `equals(MyClass)` · `new E[n]` doesn't compile.

**Huffman:** characters only in leaves · back to the root after each character · `StringBuilder` · pseudo-EOF.

---

## Short-answer drill (click to reveal)

<details><summary>Why keep a tail pointer in a linked-list queue?</summary>Enqueue adds at the back. Without <code>last</code>, you walk the whole list first: O(N) instead of O(1).</details>
<details><summary>Worst-case push on an array-backed stack? How do you make it O(1)?</summary>O(N) on the push that triggers a resize (copying everything); amortized O(1). Linked nodes make every push O(1).</details>
<details><summary>Why is a heap a bad choice for <code>contains</code>?</summary>The heap order only relates parents to their children, not siblings or cousins, so there's no way to skip subtrees: O(N).</details>
<details><summary>When would you use a TreeMap over a HashMap?</summary>When you need keys in sorted order, the min/max, a range query, or a guaranteed O(log N) worst case instead of O(1) average and O(N) worst.</details>
<details><summary>Why rehash on resize instead of copying the buckets over?</summary>The index is <code>hash % capacity</code>. Change the capacity and most elements belong in a different bucket.</details>
<details><summary>Why tombstones in open addressing?</summary>A search stops at null. Setting a removed slot to null cuts off every element that probed past it, so <code>contains</code> would wrongly say false.</details>
<details><summary>What's the worst case for a BST, and what input causes it?</summary>Sorted (or reverse-sorted) inserts give a tree of height N − 1, so every operation is O(N).</details>
<details><summary>AVL or red-black for a read-heavy workload? Write-heavy?</summary>Read-heavy: AVL (a shorter tree). Write-heavy: red-black (fewer rotations per update).</details>
<details><summary>BFS or DFS for fewest edges between two vertices?</summary>BFS. It reaches vertices in order of distance; DFS can find a long path first.</details>
<details><summary>Why does it matter that <code>java.util.PriorityQueue</code> is "not fair" for Huffman?</summary>Tied counts can come out in any order, so two programs can build different (equally good) trees. The decoder must use the encoder's exact tree, which is why the header stores the tree or the counts.</details>
<details><summary>Why is a heap stored in an array instead of linked nodes?</summary>The complete shape has no gaps, so no space is wasted, there are no pointers to store, and you can get from a child to its parent with <code>i / 2</code>.</details>
<details><summary>When would an ArrayList beat a LinkedList even for inserting at the front?</summary>For small lists, or when you also need lots of <code>get(i)</code> calls: the shift is fast in practice, and LinkedList's <code>get(i)</code> is O(N).</details>
<details><summary>Can Huffman coding make a file bigger?</summary>Yes: the header adds overhead, and if every character is about equally common, the codes are no shorter than 8 bits.</details>
<details><summary>What does "amortized O(1)" mean for ArrayList.add?</summary>An individual add can be O(N) (when it resizes), but doubling makes resizes rare enough that N adds cost O(N) in total, so O(1) each on average.</details>

---

## Practice exams: do these on paper, timed

| PDF | Problems | Lesson |
|---|---|---|
| *LL, BST, and RB Questions and Solutions* | LinkedBigInteger `add`; `rootsNotInSubtrees`; `moveChores` | [1](01-linked-lists.md), [2](02-binary-trees.md), [6](06-backtracking.md) |
| *Graphs and Heaps Questions* | n-hop neighbors; ternary heap `add`; shortest cycle; longest path; runtime table | [7](07-graphs.md), [4](04-heaps.md), [0](00-big-o.md) |
| *Hash Tables Question* | bucket iterator | [5](05-hash-tables.md) |

How to do them:
1. Set a timer (about 20 minutes per code question).
2. Write on paper. No IDE, no running code.
3. Read the rules twice: "no helper methods", "no new data structures", "O(1) hasNext". They change the solution.
4. Trace your answer on the given example by hand.
5. Then compare with the PDF's solution, and redo anything you missed from a blank page the next day.

## Exam morning checklist

- [ ] Skim the decision chart and the big table above
- [ ] Re-read "Every trap in one list"
- [ ] Write the backtracking template from memory
- [ ] Write heap percolate up and down from memory
- [ ] Say the four BST remove cases and the four AVL cases out loud
- [ ] Do two of the [tree paper drills](10-tree-drills.md#paper-drills-no-code-just-draw-click-to-check) without looking
- [ ] Say the two-step "which method runs" rule from [Lesson 11](11-midterm-topics.md#which-method-runs-two-steps)

## Older material

The final is cumulative. Encapsulation, inheritance, polymorphism and generics have their own practice PDFs (*InheritanceAndPolymorphismPractice*, *InheritanceAndPolymorphismClassQuestions*). [Lesson 11](11-midterm-topics.md) has the short version: skim it, do those PDFs only if you have time left.

---

**Back to:** [README](../README.md)
