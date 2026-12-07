# Lesson 7: Graphs

> **Exercise:** `src/Graph.java` · **Run:** `./test.sh Graph` · **Time:** ~2 h
> **Previous:** [← Lesson 6: Backtracking](06-backtracking.md) · **Next:** [Lesson 8: Huffman coding →](08-huffman.md)

---

## The idea

A graph is **vertices** (things) connected by **edges** (relationships): cities and roads, web pages and links, people and friendships. A tree is a graph with no cycles where every node has one parent. Graphs drop both rules.

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    subgraph U["Undirected: edges go both ways"]
        A1((A)) --- B1((B))
        A1 --- C1((C))
        B1 --- C1
        C1 --- D1((D))
    end
    subgraph DW["Directed + weighted: one-way edges with costs"]
        A2((A)) -->|4| B2((B))
        A2 -->|1| C2((C))
        C2 -->|2| B2
        B2 -->|1| D2((D))
        C2 -->|5| D2
    end
    U ~~~ DW
```

The left graph is the picture from the practice exam. The right one is the Dijkstra example later in this lesson.

---

## Storing a graph

For the undirected graph above:

```
Adjacency list (your Graph class)          Adjacency matrix
A: [B, C]                                       A  B  C  D
B: [A, C]                                   A   0  1  1  0
C: [A, B, D]                                B   1  0  1  0
D: [C]                                      C   1  1  0  1
                                            D   0  0  1  0
```

| | Adjacency list | Adjacency matrix |
|---|---|---|
| Space | O(V + E) | O(V²) |
| Is there an edge u → v? | O(degree of u) | **O(1)** |
| Loop over u's neighbors | **O(degree of u)** | O(V) |
| Best for | **sparse** graphs (most real ones) | dense graphs |

Your exam's class (and `src/Graph.java`):

```java
private Map<String, Vertex> vertices;      // look up a vertex by name
private static class Vertex {
    String name;
    List<Edge> adjacent;   // outgoing edges
    int scratch;           // free to use for marking
}
private static class Edge {
    Vertex dest;
    double cost;
}
```

**Call `clearAll()` at the start of every public method**, or marks left by an earlier call leak into this one.

---

## Breadth-first search (BFS): level by level, with a queue

Graph: `A→B, A→C, B→D, C→E, D→F`

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    A((A)) --> B((B))
    A --> C((C))
    B --> D((D))
    C --> E((E))
    D --> F((F))
    classDef l0 fill:#ffd166,stroke:#b8860b,color:#000
    classDef l1 fill:#a8dadc,stroke:#457b9d,color:#000
    classDef l2 fill:#b7e4c7,stroke:#2d6a4f,color:#000
    classDef l3 fill:#e0c3fc,stroke:#7b2cbf,color:#000
    class A l0
    class B,C l1
    class D,E l2
    class F l3
```

| Step | Remove from queue | Visit order | Mark and enqueue | Queue after |
|---|---|---|---|---|
| 0 | | | A | A |
| 1 | A | A | B, C | B, C |
| 2 | B | A B | D | C, D |
| 3 | C | A B C | E | D, E |
| 4 | D | A B C D | F | E, F |
| 5 | E | A B C D E | | F |
| 6 | F | A B C D E F | | |

The colors are the distances from A: yellow 0, blue 1, green 2, purple 3. **BFS reaches every vertex by the fewest edges**, so it solves unweighted shortest paths.

**Mark a vertex when you enqueue it, not when you dequeue it.** Otherwise a vertex reachable from two others gets enqueued twice.

---

## Depth-first search (DFS): go deep, then back up

Same graph, recursively:

```
dfs(A)  visit A
├── dfs(B)  visit B
│   └── dfs(D)  visit D
│       └── dfs(F)  visit F        F has no edges: return
└── dfs(C)  visit C
    └── dfs(E)  visit E
order: A B D F C E
```

Recursion keeps track of where to come back to (an explicit stack works too). Use DFS for reachability, cycle detection, and as the skeleton for backtracking.

Both BFS and DFS are **O(V + E)**: each vertex is visited once and each edge is looked at once.

---

## The key decision: mark once, or mark and unmark?

| Goal | Marking | Cost |
|---|---|---|
| Visit everything reachable (BFS, DFS, "can I reach X?") | mark once, **never unmark** | O(V + E) |
| Explore every **simple path** (count paths, longest path, n-hop neighbors, shortest cycle) | mark on the way in, **unmark on the way out** | exponential |

Why unmark? A vertex that's a dead end on one path might be fine on another.

### Walkthrough: count simple paths from A to D (exercise 7d)

Undirected graph from the exam: A–B, A–C, B–C, C–D. Every branch the backtracking tries:

```mermaid
graph TD
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    A["A"] --> AB["A B"]
    A --> AC["A C"]
    AB --> ABC["A B C"]
    ABC --> ABCD["A B C D ✓"]
    AC --> ACB["A C B (dead end: A and C marked)"]
    AC --> ACD["A C D ✓"]
    classDef good fill:#b7e4c7,stroke:#2d6a4f,color:#000
    classDef bad fill:#ffadad,stroke:#c00,color:#000
    class ABCD,ACD good
    class ACB bad
```

```java
private int countPaths(Vertex current, Vertex end) {
    if (current == end) {
        return 1;
    }
    current.scratch = 1;                         // CHOOSE: on the current path
    int count = 0;
    for (Edge e : current.adjacent) {
        if (e.dest.scratch == 0) {
            count += countPaths(e.dest, end);    // EXPLORE
        }
    }
    current.scratch = 0;                         // UN-CHOOSE: other paths may use it
    return count;
}
```

Answer: **2**. If you left C marked after the A B C D path, A C D would never be found.

The three practice exam graph questions (n-hop neighbors, shortest cycle, longest path) are this same code with different base cases and different ways of combining results.

---

## Cycle detection in a directed graph (exercise 7e)

"I reached a vertex I've already visited" does **not** mean there's a cycle:

```mermaid
graph LR
    classDef default fill:#f6f8fa,stroke:#57606a,color:#1f2328
    subgraph NO["No cycle (a diamond)"]
        A1((A)) --> B1((B))
        A1 --> C1((C))
        B1 --> D1((D))
        C1 --> D1
    end
    subgraph YES["Cycle"]
        A2((A)) --> B2((B))
        B2 --> C2((C))
        C2 --> A2
    end
    NO ~~~ YES
```

Use **three** states: 0 = not visited, 1 = **on the current path**, 2 = finished. A cycle exists only if you find an edge back to a state-1 vertex.

| Diamond | Event | States (A B C D) |
|---|---|---|
| | enter A | 1 0 0 0 |
| | enter B | 1 1 0 0 |
| | enter D | 1 1 0 1 |
| | finish D, finish B | 1 2 0 2 |
| | enter C; edge to D, which is **2** (finished): **not a cycle** | 1 2 1 2 |

In the cycle graph, C's edge leads to A, which is still **1**: cycle.

---

## Dijkstra's algorithm: cheapest path with weights (exercise 7f)

BFS counts edges. With costs, fewest edges isn't always cheapest. Dijkstra always expands the **cheapest unfinished vertex**, using a priority queue.

Graph: `A→B 4, A→C 1, C→B 2, B→D 1, C→D 5` (the directed graph at the top).

| Step | Remove (vertex, cost) | Mark done | Update | dist A B C D | Queue after |
|---|---|---|---|---|---|
| 0 | | | A = 0 | 0 ∞ ∞ ∞ | (A,0) |
| 1 | (A,0) | A | B = 4, C = 1 | 0 4 1 ∞ | (C,1) (B,4) |
| 2 | (C,1) | C | B: 1+2 = **3** < 4; D: 1+5 = 6 | 0 3 1 6 | (B,3) (B,4) (D,6) |
| 3 | (B,3) | B | D: 3+1 = **4** < 6 | 0 3 1 4 | (B,4) (D,4) (D,6) |
| 4 | (B,4) | B is already done: **skip** (stale entry) | | | (D,4) (D,6) |
| 5 | (D,4) | D | | 0 3 1 **4** | (D,6) |
| 6 | (D,6) | already done: skip | | | |

The cheapest A→D is **4** (A C B D), even though A C D has fewer edges. A vertex can be in the queue several times; skip it once it's done.

- Cost: **O(E log V)** with a heap.
- Needs **non-negative** edge costs.

---

## Cost and tradeoffs

| Algorithm | Finds | Uses | Cost |
|---|---|---|---|
| BFS | everything reachable; fewest-edge paths | queue + mark once | O(V + E) |
| DFS | everything reachable; cycles | recursion + mark once | O(V + E) |
| Dijkstra | cheapest paths (costs ≥ 0) | priority queue | O(E log V) |
| Backtracking over paths | count / longest / all simple paths | recursion + mark **and unmark** | exponential |

---

## Traps

- Not calling `clearAll()` first.
- Using DFS for "fewest edges" (DFS may find a long path first).
- Forgetting to unmark in path problems, or unmarking in a plain traversal (which makes it exponential).
- Treating "already visited" as a cycle in a directed graph.
- Dijkstra: not skipping stale queue entries, or marking a vertex done when you *add* it instead of when you *remove* it.

---

## Exercises: `src/Graph.java`

| # | Method | Practices |
|---|---|---|
| 7a | `bfsOrder` | queue, mark on enqueue |
| 7b | `edgesInShortestPath` | BFS distances |
| 7c | `dfsOrder` | recursive DFS |
| 7d | `countSimplePaths` | backtracking: mark and unmark |
| 7e | `hasCycle` | three states |
| 7f | `dijkstra` | priority queue |

### Then on paper: the practice exam questions (*Graphs and Heaps Questions*)
1. **n-hop neighbors** (problem 1): the base case is "used exactly n edges".
2. **Shortest cycle** (problem 3): the "best" pattern; an edge back to `start` ends a cycle.
3. **Longest simple path** (problem 4): the "best" pattern with `-1` as "no path".
4. **Runtime table** (problem 5): see [Lesson 0](00-big-o.md#estimating-new-runtimes-set-up-a-ratio).

<details><summary>Check yourself: why does BFS find fewest-edge paths but DFS doesn't?</summary>

BFS removes vertices in order of distance (all distance-1 vertices before any distance-2 vertex), so the first time it reaches a vertex is along a shortest path. DFS follows one branch as deep as it goes first, which may be a long way around.
</details>

<details><summary>Check yourself: what happens to <code>countSimplePaths</code> if you never unmark?</summary>

It becomes a plain DFS: every vertex is used by at most one path, so it misses paths that share vertices. On the exam graph it would find A B C D and then never get to A C D, because C stays marked.
</details>

---

**Next:** [Lesson 8: Huffman coding →](08-huffman.md)
