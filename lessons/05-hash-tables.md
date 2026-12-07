# Lesson 5: Hash Tables

> **Exercises:** `src/ChainingHashSet.java`, then `src/ProbingHashSet.java` · **Run:** `./test.sh ChainingHashSet` · **Time:** ~2 h
> **Previous:** [← Lesson 4: Heaps](04-heaps.md) · **Next:** [Lesson 6: Backtracking →](06-backtracking.md)

---

## The idea

Arrays are O(1) **if you know the index**. A hash table turns any value into an index:

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    K["value: CS 439"] -->|"hashCode()"| H["1732"]
    H -->|"% capacity (8)"| I["index 4"]
    I --> T["table[4]"]
    classDef hot fill:#ffd166,stroke:#b8860b,color:#000
    class I hot
```

Then `add`, `contains` and `remove` each look at just one spot: **O(1) on average**. That's what `HashSet` and `HashMap` do.

Lecture's warm-up idea, the **count array**: to store small non-negative ints, just use `count[value]++`. That's O(1) for everything, but it only works for small ints, and it wastes space if the values are spread out. Hashing generalizes it to any value in a table of any size.

---

## Hash functions

A good hash function:
- is **deterministic**: same value, same code, every time
- **spreads** values evenly over all the indices
- gives **similar values different codes** ("starling" vs "starting")

```
Bad:  add up the characters           Java's String.hashCode: weight each position
      "ACT" = 65 + 67 + 84 = 216      s[0]·31ⁿ⁻¹ + s[1]·31ⁿ⁻² + ... + s[n−1]
      "CAT" = 67 + 65 + 84 = 216      "ACT" and "CAT" get different codes
      → every anagram collides
```

**The contract:** if `a.equals(b)`, then `a.hashCode() == b.hashCode()`. If you override `equals`, override `hashCode` too, or equal objects land in different buckets and `contains` can't find them.

Hash codes can be **negative**, and in Java `-7 % 10` is `-7`. So:

```java
index = Math.abs(val.hashCode() % table.length);   // mod first, then abs
// Math.abs(val.hashCode()) % length breaks on Integer.MIN_VALUE: its abs is still negative
```

---

## Collisions are guaranteed

Different values will land on the same index (there are far more possible values than slots). Two ways to handle that.

### Option 1: chaining (closed addressing)

Each slot holds a **list** (a bucket) of everything that hashed there. Lecture's example, capacity 8:

| Add | hashCode | % 8 |
|---|---|---|
| "CS 314" | 6 | 6 |
| "CS 429" | 1 | 1 |
| "CS 439" | 1732 | 4 |
| "CS 331" | 12 | **4** (collision) |

```
index   bucket
  0     null
  1  →  [ "CS 429" ]
  2     null
  3     null
  4  →  [ "CS 439" ] → [ "CS 331" ]     both hashed to 4: share a bucket
  5     null
  6  →  [ "CS 314" ]
  7     null
```

`contains(x)` searches only `x`'s bucket. With a good hash function buckets stay tiny, so it's O(1).

### Option 2: open addressing (probing)

Everything lives in the array itself. On a collision, **step forward** to the next slot (wrapping around at the end) until you find an empty one.

Add 3, 13, 23 to a table of 10: they all want index 3.

```
index:   0    1    2    3    4    5    6    7    8    9
       [    |    |    |  3 | 13 | 23 |    |    |    |    ]
                         ↑    ↑    ↑
                  home of 3   13 probed 3 → 4   23 probed 3 → 4 → 5
```

### The removal problem: tombstones

Remove 13 by setting slot 4 to null, then search for 23:

```
       [    |    |    |  3 |null| 23 |    |    |    |    ]
                         ↑    ↑
            contains(23) starts here, sees 3, steps to 4, sees null → "not here"  ✗ WRONG
```

So removal writes a special **BLANK** marker (a tombstone) instead of null:

```
       [    |    |    |  3 | ▒▒ | 23 |    |    |    |    ]
                         ↑    ↑    ↑
            contains(23): 3 (no), BLANK (skip, keep going), 23 (found!)  ✓
```

| Slot | `contains` / `remove` | `add` |
|---|---|---|
| `null` | stop: not in the table | put it here |
| `BLANK` | skip, keep probing | can reuse, **but first check the value isn't further along** |
| a value | `equals`? then found; else keep probing | keep probing |

**Linear probing** steps +1 each time, which builds long runs of filled slots (clustering). **Quadratic probing** steps by growing amounts, spreading collisions out.

---

## Load factor and resizing

```
load factor = number of elements / number of slots
```

| | Chaining | Probing |
|---|---|---|
| Can go above 1? | yes (buckets just get longer) | **no**: the table must never fill |
| Typical limit | **0.75** (Java's default) | 0.5 to 0.75 (clusters grow fast) |

When the load factor passes the limit, **double the table and rehash every element**. You can't copy buckets across, because each index depends on the table's length:

```
capacity 4:   CS 314 → 6 % 4 = 2    CS 429 → 1 % 4 = 1    CS 439 → 1732 % 4 = 0
              adding CS 331 would make the load factor 1.0 > 0.75 → resize first

capacity 8:   CS 314 → 6            CS 429 → 1            CS 439 → 4     CS 331 → 4
              ↑ every element recomputed: 314 moved from 2 to 6, 439 from 0 to 4
```

A resize is O(N), but doubling makes it rare, so adds are still **O(1) amortized** (the same reasoning as ArrayList in Lesson 0).

---

## Walkthrough: the iterator (the practice exam question, exercise 5f)

Visit every element bucket by bucket. The catch: `hasNext()` must be **O(1)**, so it can't go hunting for the next non-empty bucket. Keep a count instead.

```java
private int remaining = size;        // how many next() calls are left
private int bucketIndex = -1;        // which bucket we're in
private Iterator<E> bucketIterator;  // iterator over the current bucket's list
```

The exam's table: size 3, `con = [null, [8], null, [14, 19], null]`.

| Call | What happens | remaining | bucketIndex | Returns |
|---|---|---|---|---|
| `next()` | no bucket iterator yet → skip index 0 (null) → index 1, get its iterator | 2 | 1 | **8** |
| `hasNext()` | `remaining > 0` (no searching) | 2 | 1 | true |
| `hasNext()` | same: hasNext must not change anything | 2 | 1 | true |
| `remove()` | `bucketIterator.remove()`, `size--`; bucket 1 is now empty → `con[1] = null` | 2 | 1 | |
| `next()` | bucket iterator used up → skip 2 (null) → index 3 | 1 | 3 | **14** |
| `next()` | bucket iterator still has 19 | 0 | 3 | **19** |
| `hasNext()` | `remaining == 0` | 0 | 3 | false |

Notice that `remove()` doesn't touch `remaining`. The element was already counted when `next()` returned it.

---

## Cost and tradeoffs

| | Hash table | Balanced BST (`TreeSet`) |
|---|---|---|
| add / contains / remove | **O(1) average**, O(N) worst (everything in one bucket) | O(log N) **worst** |
| sorted order, min/max, ranges | **no** | yes |
| needs | a good `hashCode` + `equals` | `compareTo` |
| iteration | O(N + capacity), arbitrary order | O(N), sorted |

| | Chaining | Probing |
|---|---|---|
| Collisions go | in the bucket's list | the next open slot |
| Remove | easy: remove from the list | needs tombstones |
| Memory | a list/node per element | just the array (but must stay emptier) |
| Gets slow when | buckets grow (high load factor, bad hash) | clusters form |

**Use a hash table** for fast membership or key lookup when you don't care about order.

---

## Traps

- Negative indices from negative hash codes.
- Forgetting to **rehash** on resize (copying buckets to the same indices).
- Probing: setting removed slots to `null`; reusing a BLANK without first checking for a duplicate further along.
- Chaining (as in your exam's class): leaving an empty list in a bucket when the rules say empty buckets are `null`.
- Using `==` instead of `.equals` on elements.

---

## Exercises

| # | File | Method | Practices |
|---|---|---|---|
| 5a | `ChainingHashSet` | `indexFor` | negative hash codes |
| 5b–5d | `ChainingHashSet` | `add`, `contains`, `remove` | bucket handling, null buckets |
| 5e | `ChainingHashSet` | `resize` | rehashing |
| 5f | `ChainingHashSet` | `HIterator` | **the practice exam question** |
| 5g–5j | `ProbingHashSet` | `indexFor`, `contains`, `add`, `remove` | probing, tombstones |
| 5k | `ProbingHashSet` | `resize` | dropping tombstones |

Do 5f **before** reading the *Hash Tables Question* PDF's answer.

<details><summary>Check yourself: why does probing need a lower load factor than chaining?</summary>

With probing, a full-ish table means long runs of occupied slots, so a search walks through many of them before it hits null. Chaining's extra elements just make one short list a little longer.
</details>

<details><summary>Check yourself: what's the worst case for a hash table, and when does it happen?</summary>

O(N) per operation, when everything lands in one bucket (or one long probe run). That happens with a bad hash function, for example one that returns the same value for everything.
</details>

---

**Next:** [Lesson 6: Recursive backtracking →](06-backtracking.md)
