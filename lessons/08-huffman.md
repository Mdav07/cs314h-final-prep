# Lesson 8: Huffman Coding

> **Exercise:** `src/Huffman.java` · **Run:** `./test.sh Huffman` · **Time:** ~1.25 h
> **Previous:** [← Lesson 7: Graphs](07-graphs.md) · **Next:** [Lesson 9: Balanced trees →](09-balanced-trees.md)

Huffman coding uses three earlier lessons at once: **maps** for counting, a **priority queue** (Lesson 4) for building, and **binary trees** (Lesson 2) for the code itself.

---

## The idea

ASCII spends 8 bits on every character. Most text uses a few characters a lot and others rarely, so give **frequent characters short codes and rare ones long codes**.

Running example from lecture: **`HAPPY HIP HOP`** (13 characters).

```
ASCII (8 bits each)          ████████████████████████████████████████████████████  104 bits
fixed 3-bit code (7 chars)   ████████████████████                                   39 bits
Huffman                      █████████████████                                      34 bits
```

### The catch: knowing where each code ends

Codes of different lengths can be ambiguous. If P = `0`, H = `1` and the space = `00`, does `00` mean "PP" or " "?

The fix is a **prefix code**: **no code is the start of another code**. Then the decoder always knows when a code is finished. A binary tree gives you one automatically, as long as **characters live only in the leaves**: left = 0, right = 1, and a character's code is its path from the root.

---

## The algorithm

1. **Count** how often each character appears.
2. Make a **leaf** for each character and put them all in a **priority queue** (smallest count first).
3. While there are 2+ trees: **remove the two smallest**, join them under a new node whose count is their **sum**, and put that back.
4. The last tree is the coding tree. Read each character's code off its path.

### Step 1: count

| P | H | space | A | I | O | Y |
|---|---|---|---|---|---|---|
| 4 | 3 | 2 | 1 | 1 | 1 | 1 |

### Steps 2–3: merge the two smallest, six times

| Round | Remove | Join into | Queue after (smallest first) |
|---|---|---|---|
| start | | | A1 I1 O1 Y1 ␣2 H3 P4 |
| 1 | A1, I1 | **(AI)2** | O1 Y1 ␣2 (AI)2 H3 P4 |
| 2 | O1, Y1 | **(OY)2** | ␣2 (AI)2 (OY)2 H3 P4 |
| 3 | ␣2, (AI)2 | **(␣AI)4** | (OY)2 H3 P4 (␣AI)4 |
| 4 | (OY)2, H3 | **(OYH)5** | P4 (␣AI)4 (OYH)5 |
| 5 | P4, (␣AI)4 | **(P␣AI)8** | (OYH)5 (P␣AI)8 |
| 6 | (OYH)5, (P␣AI)8 | **root 13** | done |

(␣ = space. The first tree removed in each round becomes the **left** child.)

### Step 4: the tree

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    R(("13")) -->|0| N5(("5"))
    R -->|1| N8(("8"))
    N5 -->|0| N2a(("2"))
    N5 -->|1| H["H · 3"]
    N2a -->|0| O["O · 1"]
    N2a -->|1| Y["Y · 1"]
    N8 -->|0| P["P · 4"]
    N8 -->|1| N4(("4"))
    N4 -->|0| SP["space · 2"]
    N4 -->|1| N2b(("2"))
    N2b -->|0| A["A · 1"]
    N2b -->|1| I["I · 1"]
    classDef leaf fill:#b7e4c7,stroke:#2d6a4f,color:#000
    class H,O,Y,P,SP,A,I leaf
```

| Char | Count | Code | Bits used |
|---|---|---|---|
| P | 4 | `10` | 8 |
| H | 3 | `01` | 6 |
| space | 2 | `110` | 6 |
| O | 1 | `000` | 3 |
| Y | 1 | `001` | 3 |
| A | 1 | `1110` | 4 |
| I | 1 | `1111` | 4 |
| | | **total** | **34** |

The most common characters (P, H) got the shortest codes. Total bits = the sum of the merged counts (2 + 2 + 4 + 5 + 8 + 13 = 34): each merge adds one bit to every character beneath it.

**Ties:** rounds 3 and 5 had ties. `java.util.PriorityQueue` isn't fair, so a different program might break ties differently and build a different tree. Every Huffman tree for these counts still totals **34 bits**.

---

## Encoding and decoding

**Encode** by looking up each character: `HOP` → `01` `000` `10` → `0100010`

**Decode** by walking the tree: `0` = go left, `1` = go right. At a leaf, output its character and jump back to the root.

| Bit | Move | Now at | Output |
|---|---|---|---|
| 0 | left | 5 | |
| 1 | right | **H** (leaf) | H → back to root |
| 0 | left | 5 | |
| 0 | left | 2 | |
| 0 | left | **O** (leaf) | O → back to root |
| 1 | right | 8 | |
| 0 | left | **P** (leaf) | P |

Result: `HOP`. No separators needed, because no code is a prefix of another.

---

## Sending the tree: the header

The receiver needs the same tree to decode. Two options:
1. Send the **counts**, and the receiver rebuilds the tree the same way.
2. Send a **flattened tree**, a preorder walk:
   - internal node → write `0`, then the left subtree, then the right subtree
   - leaf → write `1`, then the character's 8 ASCII bits

For the tree above (letters standing in for their 8 bits):

```
0 0 0 1[O] 1[Y] 1[H] 0 1[P] 0 1[␣] 0 1[A] 1[I]
│ │ │                └─ root's right subtree (8)
│ │ └─ the 2 node (O, Y)
│ └─ the 5 node
└─ root
```

Reading it back (`unflatten`): read a bit. `1` → read 8 more bits and return a leaf. `0` → build the left subtree, then the right subtree, recursively.

### The pseudo-EOF

Files are written in whole **bytes**. Our 34 data bits get padded to 40 with extra zeros, and the decoder can't tell padding from real data (`000` is a valid code: O). So add one special **pseudo-EOF** character (count 1) to the tree, write its code after the data, and have the decoder stop when it reads it.

---

## Cost and tradeoffs

- Building the tree: N distinct characters → N − 1 merges, each O(log N) with a heap.
- Compressing reads the file **twice**: once to count, once to encode.
- Huffman is **optimal** among codes that give each character a fixed bit pattern.
- It **can make a file bigger**: the header adds overhead, so small files or files where every character is about equally common may not shrink.

---

## Traps

- Putting characters in internal nodes: then some code is a prefix of another.
- Forgetting to jump back to the root after each decoded character.
- Building strings with `+=` in a loop: O(N²). Use a `StringBuilder`.
- `unflatten` needs to remember its position across recursive calls: an `int` parameter can't do that (changes don't come back to the caller), so use an `int[]` of length 1, or a field.

---

## Exercises: `src/Huffman.java`

| # | Method | Practices |
|---|---|---|
| 8a | `frequencies` | counting with a map |
| 8b | `buildTree` | priority queue merges |
| 8c | `buildCodes` | recursion carrying the path |
| 8d | `encode` | map lookups, `StringBuilder` |
| 8e | `decode` | walking the tree |
| 8f | `flatten` | preorder writing |
| 8g | `unflatten` | preorder reading, position across calls |

<details><summary>Check yourself: why must characters be in leaves only?</summary>

If a character sat in an internal node, its code would be the start of every code below it, so the decoder couldn't tell whether to stop there or keep going.
</details>

<details><summary>Check yourself: a file where all 256 byte values appear equally often. How much does Huffman save?</summary>

Nothing: the best tree is perfectly balanced, giving every character 8 bits, and the header makes the file a bit **bigger**.
</details>

---

**Next:** [Lesson 9: Balanced trees →](09-balanced-trees.md)
