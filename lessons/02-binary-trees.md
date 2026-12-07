# Lesson 2: Binary Trees

> **Exercise:** `src/IntTree.java` · **Run:** `./test.sh IntTree` · **Time:** ~1.5 h
> **Previous:** [← Lesson 1: Linked lists](01-linked-lists.md) · **Next:** [Lesson 3: Binary search trees →](03-bst.md)

---

## The idea

A linked list node has one `next`. A binary tree node has **two**: `left` and `right`. That branching is why trees are short: a million nodes fit in a tree only about 20 levels tall.

```java
private static class Node {
    int data;
    Node left;
    Node right;
}
```

Every subtree is itself a tree, so **almost every tree method is recursive**.

---

## Vocabulary

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    A(("1")) --> B(("2"))
    A --> C(("3"))
    B --> D(("4"))
    B --> E(("5"))
    classDef root fill:#ffd166,stroke:#b8860b,color:#000
    classDef leaf fill:#b7e4c7,stroke:#2d6a4f,color:#000
    class A root
    class D,E,C leaf
```

| Node | Depth (edges up to the root) | Height (edges down to the deepest leaf) | Kind |
|---|---|---|---|
| 1 | 0 | 2 | root (yellow) |
| 2 | 1 | 1 | internal |
| 3 | 1 | 0 | leaf (green) |
| 4, 5 | 2 | 0 | leaves |

- **Height of the tree** = height of the root = 2. A single node has height **0**; the empty tree has height **−1**.
- N nodes always have N − 1 edges (every node except the root has exactly one parent).

### Three shapes you must be able to draw

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    subgraph FULL["Full: every node has 0 or 2 children"]
        direction TB
        F1(("1")) --> F2(("2"))
        F1 --> F3(("3"))
        F3 --> F4(("4"))
        F3 --> F5(("5"))
    end
    subgraph COMPLETE["Complete: levels full, last level filled from the LEFT"]
        direction TB
        C1(("1")) --> C2(("2"))
        C1 --> C3(("3"))
        C2 --> C4(("4"))
    end
    subgraph PERFECT["Perfect: full AND complete"]
        direction TB
        P1(("1")) --> P2(("2"))
        P1 --> P3(("3"))
        P2 --> P4(("4"))
        P2 --> P5(("5"))
        P3 --> P6(("6"))
        P3 --> P7(("7"))
    end
    FULL ~~~ COMPLETE ~~~ PERFECT
```

- The full tree above is **not complete**: 2 has no children but 3 does, so the bottom level isn't filled from the left.
- The complete tree is **not full**: 2 has exactly one child.
- A perfect tree of height h has **2^(h+1) − 1** nodes. A complete tree with N nodes has height **⌊log₂ N⌋**. That is why heaps (Lesson 4) are complete trees.
- Full trees: leaves = internal nodes + 1. The tallest full tree with N nodes has height (N − 1) / 2 (11 nodes → 5).

---

## The recipe for every tree method

```java
public int countLeaves() {
    return countLeaves(root);          // public method kicks it off at the root
}

private int countLeaves(Node n) {
    if (n == null) {                   // 1. base case: the empty tree
        return 0;
    } else if (n.left == null && n.right == null) {
        return 1;                      // 2. sometimes a second base case: a leaf
    } else {
        return countLeaves(n.left) + countLeaves(n.right);   // 3. combine the two subtrees
    }
}
```

### Watching it work: `height()`

Each node waits for its children's answers, then returns `1 + max(left, right)`. The answers flow **up**:

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    A["1 → 1 + max(1, 0) = 2"] --> B["2 → 1 + max(0, 0) = 1"]
    A --> C["3 → 1 + max(−1, −1) = 0"]
    B --> D["4 → 1 + max(−1, −1) = 0"]
    B --> E["5 → 1 + max(−1, −1) = 0"]
```

Why −1 for an empty tree? So a leaf comes out as `1 + max(−1, −1) = 0`, with no special case.

---

## Traversals: four ways to visit every node

### Depth-first: walk around the outline

Trace a line around the tree counter-clockwise, starting at the root's left side. Each node gets passed three times:

```
                1                 record a node when you pass its...
             ↙     ↘
           2         3              LEFT side   → preorder   1 2 4 5 3
         ↙   ↘                      BOTTOM      → inorder    4 2 5 1 3
        4     5                     RIGHT side  → postorder  4 5 2 3 1
```

```java
private void inOrder(Node n, List<Integer> result) {
    if (n != null) {
        // preorder: result.add(n.data) here
        inOrder(n.left, result);
        result.add(n.data);       // inorder: between the two calls
        inOrder(n.right, result);
        // postorder: result.add(n.data) here
    }
}
```

| Traversal | Typical use |
|---|---|
| **Pre**order | copying a tree, saving its shape (Huffman's flattened header in Lesson 8) |
| **In**order | a BST comes out **sorted** (Lesson 3) |
| **Post**order | anything that needs the children's answers first: height, deleting a tree |

### Breadth-first: level order (uses a queue, not recursion)

```java
Queue<Node> queue = new LinkedList<>();
queue.add(root);
while (!queue.isEmpty()) {
    Node n = queue.remove();
    // visit n
    if (n.left != null)  queue.add(n.left);
    if (n.right != null) queue.add(n.right);
}
```

| Step | Remove | Output so far | Queue after (front → back) |
|---|---|---|---|
| 0 | | | 1 |
| 1 | 1 | 1 | 2, 3 |
| 2 | 2 | 1 2 | 3, 4, 5 |
| 3 | 3 | 1 2 3 | 4, 5 |
| 4 | 4 | 1 2 3 4 | 5 |
| 5 | 5 | 1 2 3 4 5 | (empty) |

The queue is first-in first-out, so a whole level leaves before the next one.

---

## Walkthrough: is it complete? (exercise 2f)

Do a level-order walk but **enqueue null children too**. Once you remove a null, every later item must also be null.

Tree `new IntTree(1, 2, 3, null, 4)`: node 2 has a right child but no left child.

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    A(("1")) --> B(("2"))
    A --> C(("3"))
    B -.->|"left: null"| G["gap"]
    B -->|right| D(("4"))
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    class G bad
```

| Remove | Queue after | Seen a null yet? |
|---|---|---|
| 1 | 2, 3 | no |
| 2 | 3, **null**, 4 | no |
| 3 | null, 4, null, null | no |
| null | 4, null, null | **yes** |
| 4 | | a real node after a null → **not complete** |

Use `LinkedList` as the queue: `ArrayDeque` throws an exception if you add `null`.

---

## Walkthrough: rebuild a tree from preorder + inorder (exercise 2k)

`pre = [1, 2, 4, 5, 3]`, `in = [4, 2, 5, 1, 3]`

```
Step 1   pre[0] = 1 is the root.  Find 1 in the inorder:
             in = [ 4  2  5 | 1 | 3 ]
                    left (3)       right (1)
         So the next 3 preorder values are the left subtree: pre = 1 | 2 4 5 | 3

Step 2   Left subtree: pre = [2, 4, 5], in = [4, 2, 5]
         Root 2.  in = [ 4 | 2 | 5 ]  →  left 4, right 5

Step 3   Right subtree: pre = [3], in = [3]  →  just 3
```

Result: `1(2(4,5),3)`, the tree at the top of the page. Preorder + inorder (or postorder + inorder) pins down exactly one tree. Preorder + postorder alone does not.

---

## The classic wrong answer: "is this a BST?" (exercise 2j)

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    A(("5")) --> B(("3"))
    A --> C(("8"))
    B -->|right| D(("6"))
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    class D bad
```

Every node is in order with its **parent** (3 < 5 < 8, and 6 > 3), but 6 sits in 5's **left** subtree, where everything must be less than 5. Checking only parent vs child is wrong. Pass the allowed range down instead:

```
isValid(5, min = none, max = none)
├── isValid(3, min = none, max = 5)
│   └── isValid(6, min = 3, max = 5)   ✗  6 ≥ 5
└── isValid(8, min = 5, max = none)
```

The practice exam's `rootsNotInSubtrees` is the same trap: comparing a node with its children isn't enough. You need a second recursive helper that searches the **whole** subtree, which makes it O(N²) in the worst case.

---

## Traps

- The leaf test is `n.left == null && n.right == null`. `n == null` means "no tree here", not a leaf.
- Empty tree: height −1, 0 leaves, but it **is** full and complete.
- `hasPathSum` has to stop at a **leaf**, not at any node.
- Don't add fields to count things. Return values from the recursion instead.

---

## Exercises: `src/IntTree.java`

| # | Method | Practices |
|---|---|---|
| 2a | `preOrder`, `inOrder`, `postOrder` | recursion with a list parameter |
| 2b | `levelOrder` | queue-based BFS |
| 2c | `height` | combining children's answers |
| 2d | `countLeaves` | two base cases |
| 2e | `isFull` | checking a property at every node |
| 2f | `isComplete` | BFS with nulls |
| 2g | `sumAtDepth` | passing a counter down |
| 2h | `hasPathSum` | passing a running total down |
| 2i | `mirror` | changing the tree |
| 2j | `isValidBST` | passing a range down |
| 2k | `fromPreAndInOrder` | challenge: building a tree |

### Then on paper: the practice exam question
**`rootsNotInSubtrees`** (*LL, BST, and RB Questions and Solutions*, problem 2). You need two helpers: one walks every node, and the other searches a subtree for a value.

<details><summary>Check yourself: what's the smallest tree that's complete but not full? Neither?</summary>

Complete but not full: a root with only a **left** child (2 nodes). Neither: a root with only a **right** child (2 nodes). Full but not perfect: 5 nodes, like the "Full" picture above.
</details>

<details><summary>Check yourself: what does this return?<br><code>int mystery(Node n) { if (n == null) return 0; return 1 + Math.max(mystery(n.left), mystery(n.right)); }</code></summary>

The number of **nodes** on the longest root-to-leaf path: height + 1. (It returns 0 for the empty tree instead of −1.)
</details>

---

**Next:** [Lesson 3: Binary search trees →](03-bst.md)
