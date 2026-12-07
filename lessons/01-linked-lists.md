# Lesson 1: Linked Lists

> **Exercise:** `src/IntList.java` · **Run:** `./test.sh IntList` · **Time:** ~1.5 h
> **Previous:** [← Lesson 0: Big-O](00-big-o.md) · **Next:** [Lesson 2: Binary trees →](02-binary-trees.md)

---

## The idea

An array keeps elements side by side in one block of memory. A linked list keeps each element in its own **node**, and every node points to the next one.

```
ArrayList:   [ 3 | 1 | 4 | 1 | 5 |   |   |   ]     one block: get(i) jumps straight to slot i
LinkedList:  [3]→[1]→[4]→[1]→[5]→ null              scattered nodes: get(i) walks i steps
```

Your `IntList` keeps **three fields**, and all three must stay correct after every method:

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    FIRST["first"] --> N1["3"]
    N1 --> N2["1"]
    N2 --> N3["4"]
    N3 --> NULL["null"]
    LAST["last"] --> N3
    SIZE["size = 3"]
    classDef ptr fill:#ffd166,stroke:#b8860b,color:#000
    class FIRST,LAST,SIZE ptr
```

```java
private static class Node {
    private int data;
    private Node next;
}
```

---

## The four moves everything is built from

### 1. Walk the list
```java
Node cur = first;
while (cur != null) {
    // look at cur.data
    cur = cur.next;
}
```

### 2. Insert after a node
You need the node **before** the spot. Order matters: hook the new node up first, then redirect the old pointer.

```
before:      cur
              ↓
       ... → [ 5 ] ─────────→ [ 9 ] → ...

step 1:  newNode.next = cur.next;            [ 7 ] ──┐
                                                     ↓
       ... → [ 5 ] ─────────→ [ 9 ] → ...

step 2:  cur.next = newNode;
       ... → [ 5 ] → [ 7 ] → [ 9 ] → ...
```
Do step 2 first and you lose `[ 9 ]` and everything after it.

### 3. Remove the node after a node
You can't remove a node from itself in a singly linked list: you need **the one before it**.

```
before:      cur
              ↓
       ... → [ 5 ] → [ 7 ] → [ 9 ] → ...
                      ↑ remove this

         cur.next = cur.next.next;

after: ... → [ 5 ] ─────────→ [ 9 ] → ...
                     [ 7 ]   ← nothing points here; the garbage collector frees it
```
So removal loops usually stop one early: `while (cur.next != null)` and look at `cur.next.data`.

### 4. Change the front
The first node has nothing before it, so it's always a special case:

```java
first = first.next;          // remove the first node
first = new Node(v, first);  // add a new first node
```

---

## Walkthrough: reversing a list

Three pointers: `prev` (the reversed part so far), `cur` (the node being flipped), `next` (saved so you don't lose the rest).

```java
Node prev = null;
Node cur = first;
last = first;                 // the old first node ends up last
while (cur != null) {
    Node next = cur.next;     // 1. save the rest
    cur.next = prev;          // 2. flip this arrow
    prev = cur;               // 3. move both pointers forward
    cur = next;
}
first = prev;
```

Trace on `[1, 2, 3]`:

| After pass | prev → (reversed part) | cur → (still to do) |
|---|---|---|
| start | null | 1 → 2 → 3 |
| 1 | 1 | 2 → 3 |
| 2 | 2 → 1 | 3 |
| 3 | 3 → 2 → 1 | null (done) |

Then `first = prev` (3). No new nodes, one pass: O(N) time, O(1) extra space.

---

## Edge cases: check every method against this grid

| Case | What usually breaks |
|---|---|
| Empty list | `first.next` on a null `first` → NullPointerException |
| One node | `first` and `last` are the same node; removing it must null **both** |
| Change at the front | the front has no "node before"; `first` must move |
| Change at the back | `last` must move; easy to forget |
| Several matches in a row | after removing, **don't** advance `cur`: the new `cur.next` hasn't been checked yet |

```
removeAll(3) on [1, 3, 3, 2]
         cur
          ↓
   [1] → [3] → [3] → [2]        cur.next is 3 → unlink it, DON'T move cur
   [1] → [3] → [2]              cur.next is 3 again → unlink it
   [1] → [2]                    cur.next is 2 → now move cur
```

---

## Cost and tradeoffs

| Operation | Singly linked (first + last) | Doubly linked | ArrayList |
|---|---|---|---|
| `get(i)` | O(N) | O(N) | **O(1)** |
| add / remove at the front | **O(1)** | **O(1)** | O(N) (shift everything) |
| add at the back | O(1) with `last` | O(1) | O(1) amortized |
| remove at the back | **O(N)** (need the node before `last`) | O(1) (`last.prev`) | O(1) |
| insert / remove in the middle | O(N) to find, O(1) to splice | same | O(N) shift |
| remove through an iterator | O(1) | O(1) | O(N) |
| memory | a node object per element | two pointers per element | can have empty slots |

**Pick a linked list** for lots of changes at the front, or through an iterator, with no indexing. **Pick an ArrayList** when you need `get(i)` or mostly add at the end (almost always, in practice: it's also friendlier to the CPU cache).

From the stacks and queues discussion:
- A linked-list **queue needs a tail pointer**, or every enqueue walks the whole list: O(N) instead of O(1).
- An array-backed stack's push is O(N) on the push that resizes. Linked nodes make it O(1) every time.

---

## Traps

- Forgetting to update `last` or `size`. The tests for this lesson check all three fields after every call.
- Stopping on the wrong node: `while (cur != null)` vs `while (cur.next != null)`.
- Losing the rest of the list by overwriting `next` before saving it.
- Generic lists: compare with `.equals`, not `==`.
- `private` is per class, not per object: inside `IntList` you can use `other.first` directly.

---

## Exercises: `src/IntList.java`

| # | Method | Practices |
|---|---|---|
| 1a | `removeAll(int val)` | front special case, repeated matches, updating `last` |
| 1b | `reverse()` | the three-pointer flip |
| 1c | `insertSorted(int val)` | stopping at the node before the spot |
| 1d | `stutter()` | inserting while walking (skip over what you inserted) |
| 1e | `interleave(IntList other)` | rewiring two lists at once, leftovers |

The exam rules apply: no other classes, no recursion, and don't create nodes unless the method says you can. The tests check that the original Node objects are still in the list.

### Then on paper: the practice exam question
**LinkedBigInteger `add(String value)`** (*LL, BST, and RB Questions and Solutions*, problem 1). Digits are stored backwards, ones digit first. Trace `[9, 9, 9] + "1"` before you write it:

| Step | Node digit | Digit from string | Carry in | Sum | Store | Carry out |
|---|---|---|---|---|---|---|
| 1 | 9 | 1 | 0 | 10 | 0 | 1 |
| 2 | 9 | (none) | 1 | 10 | 0 | 1 |
| 3 | 9 | (none) | 1 | 10 | 0 | 1 |
| 4 | **new node** 0 | (none) | 1 | 1 | 1 | 0 |

Result `[0, 0, 0, 1]`. The loop has to keep going while there are digits left **or** a carry is left.

<details><summary>Check yourself: why is removing the last node O(N) even when you have a <code>last</code> pointer?</summary>

After removing it, `last` has to point at the node before it, and in a singly linked list the only way to find that node is to walk from `first`.
</details>

<details><summary>Check yourself: in <code>removeAll</code>, why not just loop over every node and remove matches?</summary>

To remove a node you need the node before it. So you either look one ahead (`cur.next.data`), or carry a separate `prev` pointer. Both work; looking ahead is less code. Handle the front first, since the first node has no node before it.
</details>

---

**Next:** [Lesson 2: Binary trees →](02-binary-trees.md)
