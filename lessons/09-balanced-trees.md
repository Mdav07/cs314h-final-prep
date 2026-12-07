# Lesson 9: Balanced Trees (AVL and Red-Black)

> **Exercise:** `src/AVLTree.java` · **Run:** `./test.sh AVLTree` · **Time:** ~1 h
> **Previous:** [← Lesson 8: Huffman](08-huffman.md) · **Next:** [Lesson 10: Tree drills →](10-tree-drills.md)

---

## The problem

From [Lesson 3](03-bst.md): insert sorted values into a plain BST and it becomes a linked list. Every operation becomes O(N).

**Self-balancing trees** check the shape after every insert and delete, and fix it with small local moves called **rotations**. Height stays O(log N), guaranteed.

---

## AVL trees: the rule

Every node stores its height. For every node:

```
balance factor = height(left subtree) − height(right subtree)     must be −1, 0, or +1
```

(The height of an empty subtree is −1.)

**Balanced: every factor is −1, 0 or +1**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    A5["5 (bf +1)"] --> A3["3 (bf +1)"]
    A5 --> A8["8 (bf 0)"]
    A3 --> A1["1 (bf 0)"]
```

**Unbalanced: 5 has bf +2**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    B5["5 (bf +2)"] --> B3["3 (bf +1)"]
    B3 --> B1["1 (bf 0)"]
    class B5 bad
```

---

## Rotations

A rotation moves a child up and its parent down while **keeping the BST order** (the inorder sequence doesn't change). It's O(1): just a few pointer changes.

### Right rotation (fixes a left-heavy node)

**Before: rotateRight(n)**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef hot fill:#ffd166,stroke:#b8860b,color:#000
    N1(("n")) --> L1(("L"))
    N1 --> C1["C"]
    L1 --> A1["A"]
    L1 --> B1["B"]
    class B1 hot
```

**After: L is the new root**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef hot fill:#ffd166,stroke:#b8860b,color:#000
    L2(("L")) --> A2["A"]
    L2 --> N2(("n"))
    N2 --> B2["B"]
    N2 --> C2["C"]
    class B2 hot
```

A, B and C are whole subtrees. Only **B** changes parent (from L to n). Inorder is A L B n C both before and after.

```java
static Node rotateRight(Node n) {
    Node newRoot = n.left;
    n.left = newRoot.right;    // B moves over
    newRoot.right = n;
    updateHeight(n);           // n is lower now: update it first
    updateHeight(newRoot);
    return newRoot;            // the caller reattaches it (x = change(x))
}
```

A **left rotation** is the mirror image.

---

## The four cases

After an insert, walk back up toward the root updating heights. At the first node with balance factor **+2 or −2**, look at which side is heavy and which way that child leans.

| Case | Node | Its heavy child leans | Fix |
|---|---|---|---|
| **LL** | +2 (left-heavy) | left | rotate **right** at the node |
| **RR** | −2 (right-heavy) | right | rotate **left** at the node |
| **LR** | +2 (left-heavy) | **right** | rotate **left** at the child, then **right** at the node |
| **RL** | −2 (right-heavy) | **left** | rotate **right** at the child, then **left** at the node |

The smallest examples, three inserts each:

**LL: insert 3, 2, 1**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    classDef good fill:#b7e4c7,stroke:#2d6a4f,color:#000
    LL3(("3")) -->|L| LL2(("2"))
    LL2 -->|L| LL1(("1"))
    class LL3 bad
```

**LR: insert 3, 1, 2**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    classDef good fill:#b7e4c7,stroke:#2d6a4f,color:#000
    LR3(("3")) -->|L| LR1(("1"))
    LR1 -->|R| LR2(("2"))
    class LR3 bad
```

**Both end up as**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    classDef good fill:#b7e4c7,stroke:#2d6a4f,color:#000
    F2(("2")) --> F1(("1"))
    F2 --> F3(("3"))
    class F2 good
```

- **LL**: one right rotation at 3.
- **LR**: a single right rotation at 3 would just make it right-heavy instead. So first rotate **left at 1** (turning it into the LL shape 3 → 2 → 1), then rotate right at 3.

RR (insert 1, 2, 3) and RL (insert 1, 3, 2) are mirror images.

---

## Walkthrough: insert 1 through 7 in order

The same input that makes a plain BST a linked list:

| Insert | Problem | Fix | Tree after |
|---|---|---|---|
| 1 | | | `1` |
| 2 | | | `1(-,2)` |
| 3 | 1 has bf −2, 2 leans right | **RR**: rotate left at 1 | `2(1,3)` |
| 4 | | | `2(1,3(-,4))` |
| 5 | 3 has bf −2 | **RR** at 3 | `2(1,4(3,5))` |
| 6 | root 2 has bf −2, 4 leans right | **RR** at the root | `4(2(1,3),5(-,6))` |
| 7 | 5 has bf −2 | **RR** at 5 | `4(2(1,3),6(5,7))` |

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    N4(("4")) --> N2(("2"))
    N4 --> N6(("6"))
    N2 --> N1(("1"))
    N2 --> N3(("3"))
    N6 --> N5(("5"))
    N6 --> N7(("7"))
    classDef good fill:#b7e4c7,stroke:#2d6a4f,color:#000
    class N4,N2,N6,N1,N3,N5,N7 good
```

A perfect tree of height 2, instead of a chain of height 6.

### The code is your BST add plus one line

```java
private Node add(Node n, int val) {
    if (n == null) { size++; return new Node(val); }
    if (val < n.data)      n.left = add(n.left, val);
    else if (val > n.data) n.right = add(n.right, val);
    else                   return n;          // duplicate
    return rebalance(n);    // ← was "return n;" in a plain BST
}
```

`rebalance` updates the height, checks the balance factor, and does the rotation(s) for the matching case.

---

## Red-black trees: the rules

A looser kind of balance. Every node is colored red or black, and:

1. The **root is black**.
2. **No red node has a red child** (no two reds in a row).
3. **Every path** from a node down to a null has the **same number of black nodes**.
4. Nulls count as black.

**Valid**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef red fill:#e63946,stroke:#7a0010,color:#fff
    classDef black fill:#222222,stroke:#000,color:#fff
    V10(("10")) --> V5(("5"))
    V10 --> V20(("20"))
    V5 --> V2(("2"))
    V5 --> V7(("7"))
    V20 --> V15(("15"))
    V20 --> V30(("30"))
    class V10,V2,V7,V15,V30 black
    class V5,V20 red
```

**Invalid: red 20 has a red child**

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    classDef red fill:#e63946,stroke:#7a0010,color:#fff
    classDef black fill:#222222,stroke:#000,color:#fff
    I10(("10")) --> I5(("5"))
    I10 --> I20(("20"))
    I20 --> I30(("30"))
    class I10,I5 black
    class I20,I30 red
```

In the valid tree, every root-to-null path passes exactly 2 black nodes (10, then one of 2, 7, 15, 30).

Rules 2 and 3 together mean the longest path (alternating red and black) is at most **twice** the shortest (all black), so the height is at most about **2 log₂ N**. New nodes go in red, then get fixed with recoloring and rotations.

---

## AVL vs red-black

| | AVL | Red-black |
|---|---|---|
| Balance rule | strict: \|bf\| ≤ 1 | loose: colors |
| Height | ≤ ~1.44 log₂ N (shorter) | ≤ ~2 log₂ N |
| Lookups | a bit **faster** | a bit slower |
| Inserts/deletes | **more** rotations | fewer rotations |
| Best for | read-heavy workloads | write-heavy workloads; **Java's `TreeMap`/`TreeSet` use it** |
| Every operation | O(log N) worst case | O(log N) worst case |

Other balanced trees mentioned in discussion: splay trees (recently used keys move near the root), treaps (BST + heap priorities), and B-trees (built for disks; databases).

---

## Traps

- Updating heights in the wrong order after a rotation: the node that moved **down** first, then the new subtree root.
- Forgetting to reattach the rotated subtree: `n.left = rotateLeft(n.left)` and `return rotateRight(n)`.
- Doing a single rotation for an LR or RL case (the tree just becomes unbalanced the other way).
- Red-black: forgetting that the root must be black, or counting black nodes inconsistently (count the same way on every path).

---

## Exercises: `src/AVLTree.java`

| # | Method | Practices |
|---|---|---|
| 9a | `updateHeight` | height from stored child heights |
| 9b | `rotateRight` | the pointer moves |
| 9c | `rotateLeft` | the mirror image |
| 9d | `rebalance` | picking LL / LR / RR / RL |
| 9e | `add` | BST add + rebalance |

<details><summary>Check yourself: insert 10, 20, 30, 25, 28 into an AVL tree. What's the final tree?</summary>

10, 20, 30 → RR at 10 → `20(10,30)`. 25 → `20(10,30(25,-))`. 28 goes right of 25: 30 now has bf +2 and its left child 25 leans right, so it's **LR**: rotate left at 25, then right at 30 → `28(25,30)`. Final: **`20(10,28(25,30))`**.
</details>

<details><summary>Check yourself: can a red-black tree have a black node with a black child?</summary>

Yes. The rules only forbid red-red. Black under black is fine, as long as every path's black count still matches.
</details>

---

**Next:** [Lesson 10: Tree drills →](10-tree-drills.md)
