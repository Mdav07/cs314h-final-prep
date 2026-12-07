import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * TOPIC 7: GRAPHS                  run:  ./test.sh Graph
 * Lesson: lessons/07-graphs.md (read it first)
 *
 * Built exactly like the Graph class on your practice exam: vertices are looked up by name, each
 * Vertex keeps a list of outgoing Edges, and each vertex has a scratch int for marking.
 * Edges are DIRECTED (addUndirectedEdge just adds both directions).
 *
 * Always call clearAll() at the start of a public method so old marks don't leak in.
 * Visit neighbors in the order they appear in the adjacency list (the tests depend on it).
 *
 * Two different ways to use scratch, and knowing which you need is half of every graph question:
 *   - TRAVERSAL (bfs, dfs, reachability): mark a vertex once and never unmark it. O(V + E).
 *   - BACKTRACKING (count / longest / all simple paths): mark on the way in, UNMARK on the way out,
 *     so a different path can go through that vertex later. Exponential in the worst case.
 *
 * You may write private helpers and private classes.
 */
public class Graph {
    public static final double INFINITY = Double.POSITIVE_INFINITY;

    private final Map<String, Vertex> vertices = new HashMap<>();

    private static class Vertex {
        private String name;
        private List<Edge> adjacent = new ArrayList<>();
        private int scratch;        // free for marking: 0 after clearAll()
        private double distance;    // free for path algorithms: INFINITY after clearAll()
        private Vertex prev;        // free for path algorithms: null after clearAll()

        private Vertex(String name) {
            this.name = name;
        }
    }

    private static class Edge {
        private Vertex dest;
        private double cost;

        private Edge(Vertex dest, double cost) {
            this.dest = dest;
            this.cost = cost;
        }
    }

    // A vertex and the total cost to reach it, ordered by cost. For Dijkstra's priority queue.
    private static class Path implements Comparable<Path> {
        private Vertex dest;
        private double cost;

        private Path(Vertex dest, double cost) {
            this.dest = dest;
            this.cost = cost;
        }

        public int compareTo(Path other) {
            return Double.compare(cost, other.cost);
        }
    }

    // ===================== GIVEN CODE (used by the tests) =====================

    // Adds a one-way edge. Creates either vertex if it doesn't exist yet.
    public void addEdge(String source, String dest, double cost) {
        getVertex(source).adjacent.add(new Edge(getVertex(dest), cost));
    }

    public void addEdge(String source, String dest) {
        addEdge(source, dest, 1);
    }

    // Adds edges both ways.
    public void addUndirectedEdge(String a, String b) {
        addEdge(a, b);
        addEdge(b, a);
    }

    public void addVertex(String name) {
        getVertex(name);
    }

    private Vertex getVertex(String name) {
        Vertex v = vertices.get(name);
        if (v == null) {
            v = new Vertex(name);
            vertices.put(name, v);
        }
        return v;
    }

    // Resets every vertex's scratch, distance and prev.
    private void clearAll() {
        for (Vertex v : vertices.values()) {
            v.scratch = 0;
            v.distance = INFINITY;
            v.prev = null;
        }
    }

    // ===================== YOUR CODE =====================

    /**
     * 7a. Names in the order breadth-first search visits them, starting at start.
     * Use a Queue<Vertex>. Mark a vertex when you ENQUEUE it (not when you dequeue), or it can end
     * up in the queue more than once.
     *   A->B, A->C, B->D, C->E, D->F:   bfsOrder("A") = [A, B, C, D, E, F]
     */
    public List<String> bfsOrder(String start) {
        return new ArrayList<>(); // TODO
    }

    /**
     * 7b. Fewest edges from start to end (unweighted shortest path), or -1 if end is unreachable.
     * BFS reaches vertices in order of distance, so the first time you reach a vertex is the shortest
     * way there. Use the distance field (INFINITY means "not reached yet").
     * Why doesn't DFS work for this?
     */
    public int edgesInShortestPath(String start, String end) {
        return 0; // TODO
    }

    /**
     * 7c. Names in the order a recursive depth-first search visits them.
     *   same graph as 7a:   dfsOrder("A") = [A, B, D, F, C, E]
     */
    public List<String> dfsOrder(String start) {
        return new ArrayList<>(); // TODO
    }

    /**
     * 7d. How many SIMPLE paths (no repeated vertex) go from start to end?
     *   Undirected A-B, A-C, B-C, C-D (the practice exam's picture):
     *   countSimplePaths("A", "D") = 2      (A C D  and  A B C D)
     * This is backtracking: mark current, recurse into unmarked neighbors, UNMARK current.
     * Practice-exam versions of this same shape: n-hop neighbors, shortest cycle, longest path.
     */
    public int countSimplePaths(String start, String end) {
        return 0; // TODO
    }

    /**
     * 7e. Does the (directed) graph contain a cycle anywhere?
     *   A->B, B->C          false
     *   A->B, B->C, C->A    true
     *   A->B, A->C, B->D, C->D    false  <- "D was already visited" does NOT mean there's a cycle!
     * Use three states in scratch: 0 = not visited, 1 = on the current DFS path, 2 = completely done.
     * A cycle exists only when you find an edge to a vertex in state 1.
     * Start a DFS from every vertex that is still 0 (the graph might not be connected).
     */
    public boolean hasCycle() {
        return false; // TODO
    }

    /**
     * 7f. Dijkstra's algorithm: the cheapest total cost from start to end, or INFINITY if unreachable.
     * Edge costs are non-negative.
     *   A->B 4, A->C 1, C->B 2, B->D 1, C->D 5:   dijkstra("A", "D") = 4.0   (A C B D)
     *
     * 1. clearAll(). Set start's distance to 0 and add new Path(start, 0) to a PriorityQueue<Path>.
     * 2. While the queue isn't empty: remove the cheapest Path. If its vertex is already done
     *    (scratch == 1), skip it. Otherwise mark it done, and for each edge, if
     *    v.distance + edge.cost < edge.dest.distance, update edge.dest.distance (and prev) and add a
     *    new Path(edge.dest, newDistance).
     * 3. Return end's distance.
     * Why skip "already done" entries? A vertex can be in the queue several times with old costs.
     * Runtime: O(E log V) with a heap.
     */
    public double dijkstra(String start, String end) {
        return 0; // TODO
    }
}
