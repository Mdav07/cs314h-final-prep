# Lesson 10: Tree Drills (exam-style tree problems)

> **Exercise:** `src/TreeDrills.java` · **Run:** `./test.sh TreeDrills` · **Time:** ~2 h
> **Previous:** [← Lesson 9: Balanced trees](09-balanced-trees.md) · **Next:** [Lesson 11: Midterm topics →](11-midterm-topics.md)

**The TA said to focus on trees.** Trees show up in five lessons: plain trees (2), BSTs (3), heaps (4), Huffman (8) and AVL/red-black (9). This lesson collects the **patterns behind every tree question**, then drills them: in code (`TreeDrills.java`) and on paper (bottom of this page).

Do Lessons 2 and 3 first.

---

## The patterns

| # | Pattern | Signal in the question | Exercise |
|---|---|---|---|
| 1 | Compute and combine | "count", "sum", "is every node..." | 10a `countOneChild` |
| 2 | `x = change(x)` | "remove", "trim", "add", anything that changes **structure** | 10b `removeLeaves`, 10c `trim` |
| 3 | Walk a BST with a loop | "BST", "O(height)", "no recursion" | 10e `lowestCommonAncestor` |
| 4 | Build from a range | "construct", "from an array" | 10f `fromSorted` |
| 5 | Carry a path down | "every path", "root-to-leaf" | 10g `rootToLeafPaths` |
| 6 | One pass with a signal value | "O(N)", "is balanced", "is valid" | 10h `isBalanced` |
| 7 | Level order with a flag | "complete", "heap", "level by level" | 10i `isMinHeap` |
| 8 | Iterator with a stack | "iterator", "hasNext O(1)", "don't copy the tree" | 10j `InOrderIterator` |

Plus 10d, `equals`: the equals recipe from [Lesson 11](11-midterm-topics.md#equals-and-hashcode) applied to a tree.

All the examples below use this BST:

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    N8(("8")) --> N3(("3"))
    N8 --> N10(("10"))
    N3 --> N1(("1"))
    N3 --> N6(("6"))
    N10 ~~~ X1[" "]
    N10 --> N14(("14"))
    N6 --> N4(("4"))
    N6 --> N7(("7"))
    N14 --> N13(("13"))
    N14 ~~~ X2[" "]
    classDef empty fill:none,stroke:none
    class X1,X2 empty
```

`8(3(1,6(4,7)),10(-,14(13,-)))` in the exercises' shape notation.

---

## Pattern 2: `x = change(x)` changes the structure

**Rule:** if a method can remove, replace or add a node, the helper **returns the new root of the subtree it was handed**, and the caller stores it: `n.left = helper(n.left)`. The public method does `root = helper(root)`. Then the parent never needs to know what happened below it.

### `removeLeaves`: a leaf returns null

```java
private Node removeLeaves(Node n) {
    if (n == null) return null;
    if (n.left == null && n.right == null) return null;   // I'm a leaf: my parent drops me
    n.left = removeLeaves(n.left);
    n.right = removeLeaves(n.right);
    return n;                                             // I stay
}
```

On the BST above, the leaves 1, 4, 7 and 13 go: `8(3(-,6),10(-,14))`. Nodes that *become* leaves (6, 14) stay, because each node is checked before its children are removed.

### `trim(low, high)`: drop whole subtrees at once

Trim to 5..13. If a node is **too small**, so is its whole left subtree (BST order), so the answer for that spot is the trimmed **right** subtree. Too big: the trimmed **left** subtree.

**Before** (red = out of range)

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef out fill:#ffadad,stroke:#c00,color:#000
    N8(("8")) --> N3(("3"))
    N8 --> N10(("10"))
    N3 --> N1(("1"))
    N3 --> N6(("6"))
    N10 ~~~ X1[" "]
    N10 --> N14(("14"))
    N6 --> N4(("4"))
    N6 --> N7(("7"))
    N14 --> N13(("13"))
    N14 ~~~ X2[" "]
    classDef empty fill:none,stroke:none
    class X1,X2 empty
    class N3,N1,N4,N14 out
```

| Call | Node | Decision | Returns |
|---|---|---|---|
| trim(8) | 8 | in range: trim both children | 8 |
| trim(3) | 3 | 3 < 5: return trim(3's **right**) | 6 |
| trim(6) | 6 | in range | 6 |
| trim(4) | 4 | 4 < 5: return trim(4's right) = null | null |
| trim(7) | 7 | in range | 7 |
| trim(10) | 10 | in range | 10 |
| trim(14) | 14 | 14 > 13: return trim(14's **left**) | 13 |

**After**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    N8(("8")) --> N6(("6"))
    N8 --> N10(("10"))
    N6 ~~~ X1[" "]
    N6 --> N7(("7"))
    N10 ~~~ X2[" "]
    N10 --> N13(("13"))
    classDef empty fill:none,stroke:none
    class X1,X2 empty
```

`trim(3)` never looks at 1: the BST order says it's out of range without checking. And no nodes are created: 6 just gets reattached under 8.

---

## Pattern 3: walk a BST with a loop

Lowest common ancestor of a and b: go down from the root. While both values are on the same side, go that way. **The first node where they split (or that equals one of them) is the answer.**

`lowestCommonAncestor(4, 7)`: 8 (both smaller, go left) → 3 (both bigger, go right) → **6** (4 left, 7 right: split).

```java
Node cur = root;
while (cur != null) {
    if (a < cur.data && b < cur.data)      cur = cur.left;
    else if (a > cur.data && b > cur.data) cur = cur.right;
    else                                   return cur.data;
}
```

O(height), no recursion, no extra space. The same loop shape as BST `contains`.

---

## Pattern 4: build from a range

`build(sorted, lo, hi)` returns the root of a tree made from `sorted[lo..hi]`: the middle value is the root, the left half builds the left subtree, the right half the right subtree.

| Call | mid | Node | Then builds |
|---|---|---|---|
| build(0, 6) | 3 | **4** | (0, 2) and (4, 6) |
| build(0, 2) | 1 | 2 | (0, 0) → 1 and (2, 2) → 3 |
| build(4, 6) | 5 | 6 | (4, 4) → 5 and (6, 6) → 7 |

Result `4(2(1,3),6(5,7))`, height 2: the minimum for 7 nodes. Each value becomes one node: **O(N)**. Inserting the values one by one into a plain BST instead gives a chain (sorted input!).

---

## Pattern 5: carry a path down (backtracking on a tree)

Every root-to-leaf path is a decision tree you already know from [Lesson 6](06-backtracking.md): **add** the node to the path, **explore** the children, **remove** it on the way back.

| Step | Path | Output |
|---|---|---|
| enter 8, 3, 1 | 8 3 1 | leaf → **"8 3 1"** |
| back up, enter 6, 4 | 8 3 6 4 | leaf → **"8 3 6 4"** |
| back up, enter 7 | 8 3 6 7 | leaf → **"8 3 6 7"** |
| back to 8, enter 10, 14, 13 | 8 10 14 13 | leaf → **"8 10 14 13"** |

Forget the remove and the path keeps growing: the second answer would be "8 3 1 6 4".

---

## Pattern 6: one pass with a signal value

"Is the tree AVL-balanced?" The obvious answer calls `height()` at every node:

```java
return Math.abs(height(n.left) - height(n.right)) <= 1 && isBalanced(n.left) && isBalanced(n.right);
```

Each `height` call walks its whole subtree, so a node is re-walked once for every ancestor:

| Tree | Cost of calling height() everywhere | One-pass version |
|---|---|---|
| balanced | O(N log N) | **O(N)** |
| a chain | O(N²) | **O(N)** |

**Fix:** one helper that returns the height, and a value that can't be a height (−2) to mean "something below is unbalanced". Check for −2 right after each recursive call and pass it straight up. The same trick works for "is this a valid red-black tree": return the black height, or −1 when a rule breaks.

---

## Pattern 7: level order with a flag

A heap is a tree that is (1) complete and (2) every child ≥ its parent. Walk it level by level. **Once you see a missing child, no later node may have any child.**

`1(3(-,5),2)`:

| Node | Left child | Right child | sawGap |
|---|---|---|---|
| 1 | 3 ≥ 1 ✓ | 2 ≥ 1 ✓ | no |
| 3 | missing | | **yes** |
| 3 | | 5 exists but sawGap → **not complete: false** | |

---

## Pattern 8: an iterator with a stack

In-order without copying the tree. The stack holds the nodes **whose left side has been handled but that haven't been returned yet**.

- **Constructor:** push the root and its whole left edge.
- **next():** pop a node, push the left edge of its **right** child, return the popped value.
- **hasNext():** is the stack non-empty? O(1).

For `4(2(1,3),6)` (stack top first):

| Call | Pop | Then push (left edge of the right child) | Stack after | Returns |
|---|---|---|---|---|
| constructor | | 4, 2, 1 | 1 2 4 | |
| next | 1 | nothing | 2 4 | 1 |
| next | 2 | 3 | 3 4 | 2 |
| next | 3 | nothing | 4 | 3 |
| next | 4 | 6 | 6 | 4 |
| next | 6 | nothing | (empty) | 6 |

Extra space: O(height). Each node is pushed and popped once, so N calls to `next` cost O(N) total: **O(1) amortized** per call.

---

## Traps

- Changing the structure without `x = change(x)`: setting a local variable `n = null` changes nothing in the tree.
- `trim`: checking `n.data` only against its parent. Use the range, and remember a whole subtree can go.
- `isBalanced`: only checking the root. Every node must be balanced.
- `isMinHeap`: checking order but not completeness (or the reverse).
- Iterator: building a list of all values in the constructor (O(N) space, and against the rules).
- `equals` with the wrong signature: see [Lesson 11](11-midterm-topics.md#equals-and-hashcode).

---

## Exercises: `src/TreeDrills.java`

| # | Method | Pattern |
|---|---|---|
| 10a | `countOneChild` | compute and combine (warm-up) |
| 10b | `removeLeaves` | x = change(x) |
| 10c | `trim` | x = change(x) + BST order |
| 10d | `equals` | the equals recipe, recursively |
| 10e | `lowestCommonAncestor` | BST loop |
| 10f | `fromSorted` | build from a range |
| 10g | `rootToLeafPaths` | backtracking on a tree |
| 10h | `isBalanced` | one pass, signal value |
| 10i | `isMinHeap` | level order + flag |
| 10j | `InOrderIterator` | iterator with a stack (challenge) |

---

## Paper drills: no code, just draw (click to check)

Exams always have a few of these. Draw each tree by hand first.

<details><summary>1. Insert 50, 30, 70, 20, 40, 60, 80, 35 into an empty BST. Give the preorder and postorder.</summary>

Tree: `50(30(20,40(35,-)),70(60,80))`.
Preorder: **50 30 20 40 35 70 60 80**. Postorder: **20 35 40 30 60 80 70 50**. (Inorder is always sorted.)
</details>

<details><summary>2. In that tree, remove 30 using the predecessor.</summary>

30 has two children. Its predecessor is the largest value in its left subtree: **20**. Copy 20 into 30's node, then remove the old 20 (a leaf): `50(20(-,40(35,-)),70(60,80))`.
</details>

<details><summary>3. Insert 10, 20, 30, 40, 50, 25 into an empty AVL tree. Name each rotation.</summary>

- 30: 10 has bf −2, leans right: **RR** → `20(10,30)`.
- 40: fine → `20(10,30(-,40))`.
- 50: 30 has bf −2: **RR** at 30 → `20(10,40(30,50))`.
- 25: goes under 30's left → root 20 has bf −2, and its right child 40 leans **left**: **RL**. Rotate right at 40 → `20(10,30(25,40(-,50)))`, then left at 20.

Final: **`30(20(10,25),40(-,50))`**.
</details>

<details><summary>4. Add 5, 3, 8, 1, 9, 2 to an empty min heap (index 0 unused). Show the array. Then remove once.</summary>

- add 5: `[5]` · add 3: swap with 5 → `[3, 5]` · add 8: `[3, 5, 8]`
- add 1 (index 4): swap with 5 (index 2), then with 3 (index 1) → `[1, 3, 8, 5]`
- add 9 (index 5): parent 3 is smaller → `[1, 3, 8, 5, 9]`
- add 2 (index 6): swap with 8 (index 3), parent 1 is smaller → **`[1, 3, 2, 5, 9, 8]`**

Remove: return 1, move the last (8) to the root → `[8, 3, 2, 5, 9]`. Smaller child is 2 (index 3): swap → **`[2, 3, 8, 5, 9]`**. 8 has no children at index 6 or 7: done.
</details>

<details><summary>5. Preorder 1 2 4 5 3 6, inorder 4 2 5 1 6 3. Draw the tree and give the postorder.</summary>

Preorder's first value (1) is the root. In the inorder, left of 1 is {4, 2, 5}, right is {6, 3}. Repeat on each side: `1(2(4,5),3(6,-))`. Postorder: **4 5 2 6 3 1**.
</details>

<details><summary>6. Valid red-black tree? Root 10 black; its children 5 black and 20 red; 20's children 15 and 30, both black.</summary>

**Yes.** The root is black, no red node has a red child, and every path to a null passes 2 black nodes (10 then 5; or 10, then 15 or 30).
If 5 were red instead, the path 10 → 5 → null would pass 1 black node and the others 2: **invalid** (rule 3).
</details>

<details><summary>7. What's the worst-case cost of contains in a BST, an AVL tree, a red-black tree, and a heap, with N values?</summary>

BST **O(N)** (a chain). AVL and red-black **O(log N)**. Heap **O(N)**: the heap order doesn't say which subtree a value is in, so you may have to check everything.
</details>

<details><summary>8. A complete binary tree has 100 nodes. What is its height, and how many leaves does it have?</summary>

Height ⌊log₂ 100⌋ = **6**. Leaves: in a heap array, nodes N/2 + 1 to N have no children, so **50** leaves (indices 51–100).
</details>

---

**Next:** [Lesson 11: Midterm topics →](11-midterm-topics.md)
