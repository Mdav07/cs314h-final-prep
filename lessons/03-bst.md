# Lesson 3: Binary Search Trees

> **Exercise:** `src/BST.java` · **Run:** `./test.sh BST` · **Time:** ~1.5 h
> **Previous:** [← Lesson 2: Binary trees](02-binary-trees.md) · **Next:** [Lesson 4: Heaps →](04-heaps.md)

---

## The idea

A binary tree with one rule: **for every node, everything in its left subtree is smaller and everything in its right subtree is larger.** No duplicates, so it's a set (Java's `TreeSet` and `TreeMap` are BSTs).

That rule means each comparison throws away a whole subtree, like binary search on a sorted array, but with fast inserts too.

The tree used all through this lesson:

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    N50(("50")) --> N30(("30"))
    N50 --> N70(("70"))
    N30 --> N20(("20"))
    N30 --> N40(("40"))
    N70 --> N60(("60"))
    N70 --> N80(("80"))
    N40 --> N35(("35"))
    N40 --> N45(("45"))
```

**Inorder traversal of a BST is sorted:** 20 30 35 40 45 50 60 70 80. That's a quick way to check whether a tree is a BST.

---

## Searching: one path from the root

`contains(45)`: compare, go left or right, repeat.

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    N50(("50")) -->|"45 < 50: go left"| N30(("30"))
    N50 --> N70(("70"))
    N30 --> N20(("20"))
    N30 -->|"45 > 30: go right"| N40(("40"))
    N70 --> N60(("60"))
    N70 --> N80(("80"))
    N40 --> N35(("35"))
    N40 -->|"45 > 40: go right"| N45(("45"))
    classDef hot fill:#ffd166,stroke:#b8860b,color:#000
    classDef found fill:#b7e4c7,stroke:#2d6a4f,color:#000
    class N50,N30,N40 hot
    class N45 found
```

`contains(36)` follows 50 → 30 → 40 → 35 and then tries 35's right child, which is null. **Falling off the tree means it isn't there.**

```java
Node<E> cur = root;
while (cur != null) {
    int cmp = val.compareTo(cur.data);   // generics: compareTo, never < or ==
    if (cmp == 0) return true;
    cur = (cmp < 0) ? cur.left : cur.right;
}
return false;
```

Cost: O(h), where h is the tree's height.

---

## Adding: the `x = change(x)` pattern

Search for the value; where you fall off the tree is where it belongs. The trick is making the parent point at the new node without parent pointers: **the helper returns the root of the subtree it was given, and the caller reattaches it.**

```java
public boolean add(E val) {
    int oldSize = size;
    root = add(root, val);          // root might change (if the tree was empty)
    return size > oldSize;
}

private Node<E> add(Node<E> n, E val) {
    if (n == null) {                // fell off the tree: this is the spot
        size++;
        return new Node<>(val);
    }
    int cmp = val.compareTo(n.data);
    if (cmp < 0) {
        n.left = add(n.left, val);   // reattach whatever comes back
    } else if (cmp > 0) {
        n.right = add(n.right, val);
    }                                // cmp == 0: duplicate, change nothing
    return n;                        // this subtree's root didn't change
}
```

Trace of `add(42)`:

```
root = add(50, 42)
        └─ 50.left = add(30, 42)
                      └─ 30.right = add(40, 42)
                                     └─ 40.right = add(45, 42)
                                                    └─ 45.left = add(null, 42)
                                                                 → returns NEW node 42
                                                    returns 45   (45.left is now 42)
                                     returns 40
                      returns 30
        returns 50
```

Every node on the path gets its child reassigned. Only the bottom one actually changes; the others reassign the same child they already had.

---

## Shape depends on insertion order

The same values in a different order give a different tree.

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    subgraph BAD["Insert 1, 2, 3, 4, 5 → height 4 (a linked list)"]
        direction TB
        A1(("1")) -->|R| A2(("2"))
        A2 -->|R| A3(("3"))
        A3 -->|R| A4(("4"))
        A4 -->|R| A5(("5"))
    end
    subgraph GOOD["Insert 3, 1, 4, 2, 5 → height 2"]
        direction TB
        B3(("3")) --> B1(("1"))
        B3 --> B4(("4"))
        B1 -->|R| B2(("2"))
        B4 -->|R| B5(("5"))
    end
    BAD ~~~ GOOD
```

- **Random order**: height is O(log N) with high probability, so everything is O(log N).
- **Sorted order**: height N − 1, so everything is **O(N)**, no better than a linked list.

That's the motivation for self-balancing trees ([Lesson 9](09-balanced-trees.md)).

---

## Removing: four cases

First search for the node, using the same `x = change(x)` pattern so the parent gets reattached. Then:

### Case 1: not found → do nothing

### Case 2: leaf → return `null` (the parent now points to nothing)

### Case 3: one child → return that child (the parent skips over this node)

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    subgraph BEFORE["remove(40): 40 has one child"]
        direction TB
        X30(("30")) --> X20(("20"))
        X30 --> X40(("40"))
        X40 -->|R| X45(("45"))
    end
    subgraph AFTER["after: 30 points straight at 45"]
        direction TB
        Y30(("30")) --> Y20(("20"))
        Y30 --> Y45(("45"))
    end
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    class X40 bad
    BEFORE ~~~ AFTER
```

```java
} else if (n.left == null) {
    size--;
    return n.right;    // covers the leaf case too: n.right is null
} else if (n.right == null) {
    size--;
    return n.left;
}
```

### Case 4: two children → copy in the predecessor, then remove the predecessor

Neither child can simply move up. Replace the value with the **largest value in the left subtree** (the in-order predecessor: go left once, then right as far as you can). It's bigger than everything else on the left and smaller than everything on the right, so the BST rule still holds. (The smallest value in the right subtree, the successor, also works. The tests here expect the predecessor.)

`remove(50)`:

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    subgraph BEFORE["1. Find the max of 50's left subtree: 45"]
        direction TB
        A50(("50")) --> A30(("30"))
        A50 --> A70(("70"))
        A30 --> A20(("20"))
        A30 --> A40(("40"))
        A70 --> A60(("60"))
        A70 --> A80(("80"))
        A40 --> A35(("35"))
        A40 --> A45(("45"))
    end
    subgraph AFTER["2. Copy 45 into the root, then remove the old 45 (a leaf)"]
        direction TB
        B45(("45")) --> B30(("30"))
        B45 --> B70(("70"))
        B30 --> B20(("20"))
        B30 --> B40(("40"))
        B70 --> B60(("60"))
        B70 --> B80(("80"))
        B40 -->|L| B35(("35"))
    end
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    classDef hot fill:#ffd166,stroke:#b8860b,color:#000
    class A50 bad
    class A45,B45 hot
    BEFORE ~~~ AFTER
```

```java
} else {
    E predecessor = max(n.left);
    n.data = predecessor;
    n.left = remove(n.left, predecessor);   // the predecessor has no right child, so this is case 2 or 3
}
```

---

## Pruning: don't visit what can't matter (exercise 3g)

`countInRange(33, 52)`: if a node is **below the range**, nothing in its left subtree can be in range either, so skip it. Same on the right.

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    N50(("50 ✓")) --> N30(("30"))
    N50 --> N70(("70"))
    N30 -.->|"30 < 33: skip left"| N20(("20"))
    N30 --> N40(("40 ✓"))
    N70 --> N60(("60"))
    N70 -.->|"70 > 52: skip right"| N80(("80"))
    N40 --> N35(("35 ✓"))
    N40 --> N45(("45 ✓"))
    classDef good fill:#b7e4c7,stroke:#2d6a4f,color:#000
    classDef dim fill:#eeeeee,stroke:#bbbbbb,color:#999999
    class N50,N40,N35,N45 good
    class N20,N80 dim
```

The answer is 4, and the gray subtrees are never visited. In a balanced tree this is about O(log N + answer) instead of O(N).

---

## Cost and tradeoffs

| | BST (unbalanced) | Balanced BST (AVL / red-black) | Hash table | Sorted array |
|---|---|---|---|---|
| contains / add / remove | O(log N) average, **O(N) worst** | O(log N) **worst** | O(1) average | O(log N) / O(N) / O(N) |
| min / max | O(h) | O(log N) | O(N) | O(1) |
| sorted iteration | O(N) inorder | O(N) | needs a sort: O(N log N) | O(N) |
| range queries | yes, with pruning | yes | no | yes |

**Use a BST** (a balanced one, in practice: `TreeMap`) when you need **order**: sorted output, min/max, "everything between a and b", the next-largest key.

---

## Traps

- Comparing generics with `<` or `==` instead of `compareTo`.
- Forgetting `n.left = ...` / `n.right = ...` / `root = ...`: the change happens but never gets attached.
- Case 4: copying the predecessor in but **forgetting to remove** the original.
- Changing `size` for a duplicate add or a remove that didn't find anything.

---

## Exercises: `src/BST.java`

| # | Method | Practices |
|---|---|---|
| 3a | `add` | `x = change(x)` |
| 3b | `contains` | iterative search |
| 3c | `min`, `max` | walking one direction |
| 3d | `remove` | all four cases |
| 3e | `height` | why sorted input hurts |
| 3f | `inOrder` | sorted output |
| 3g | `countInRange` | pruning |
| 3h | `kthSmallest` | stopping an inorder walk early |

<details><summary>Check yourself: which insertion orders of {1, 2, 3} give a tree of height 1?</summary>

Only those that insert 2 first: (2, 1, 3) and (2, 3, 1). The other four orders all give height 2.
</details>

<details><summary>Check yourself: why can't the in-order predecessor have a right child?</summary>

It's the **largest** value in that subtree. If it had a right child, the child would be larger still.
</details>

---

**Next:** [Lesson 4: Heaps →](04-heaps.md)
