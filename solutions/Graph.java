import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * A directed, weighted graph stored as adjacency lists.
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

    // ===================== SOLUTIONS =====================

    //Mark when enqueued, not when dequeued, so nothing gets in the queue twice
    public List<String> bfsOrder(String start) {
        clearAll();
        List<String> order = new ArrayList<>();
        Queue<Vertex> queue = new LinkedList<>();
        Vertex s = vertices.get(start);
        s.scratch = 1;
        queue.add(s);
        while (!queue.isEmpty()) {
            Vertex v = queue.remove();
            order.add(v.name);
            for (Edge e : v.adjacent) {
                if (e.dest.scratch == 0) {
                    e.dest.scratch = 1;
                    queue.add(e.dest);
                }
            }
        }
        return order;
    }

    //BFS again, but each vertex's distance is its parent's plus one
    public int edgesInShortestPath(String start, String end) {
        clearAll();
        Queue<Vertex> queue = new LinkedList<>();
        Vertex s = vertices.get(start);
        s.distance = 0;
        queue.add(s);
        while (!queue.isEmpty()) {
            Vertex v = queue.remove();
            if (v.name.equals(end)) {
                return (int) v.distance;
            }
            for (Edge e : v.adjacent) {
                if (e.dest.distance == INFINITY) {
                    e.dest.distance = v.distance + 1;
                    queue.add(e.dest);
                }
            }
        }
        return -1;
    }

    //Visit, mark, then recurse into each unmarked neighbor (marks stay: this is not backtracking)
    public List<String> dfsOrder(String start) {
        clearAll();
        List<String> order = new ArrayList<>();
        dfs(vertices.get(start), order);
        return order;
    }

    private void dfs(Vertex v, List<String> order) {
        v.scratch = 1;
        order.add(v.name);
        for (Edge e : v.adjacent) {
            if (e.dest.scratch == 0) {
                dfs(e.dest, order);
            }
        }
    }

    //Mark on the way in, UNmark on the way out so other paths can reuse the vertex
    public int countSimplePaths(String start, String end) {
        clearAll();
        return countPaths(vertices.get(start), vertices.get(end));
    }

    private int countPaths(Vertex current, Vertex end) {
        if (current == end) {
            return 1;
        }
        current.scratch = 1;
        int count = 0;
        for (Edge e : current.adjacent) {
            if (e.dest.scratch == 0) {
                count += countPaths(e.dest, end);
            }
        }
        current.scratch = 0;
        return count;
    }

    //0 = unvisited, 1 = on the current path, 2 = finished; an edge back to a 1 is a cycle
    public boolean hasCycle() {
        clearAll();
        for (Vertex v : vertices.values()) {
            if (v.scratch == 0 && cycleFrom(v)) {
                return true;
            }
        }
        return false;
    }

    private boolean cycleFrom(Vertex v) {
        v.scratch = 1;
        for (Edge e : v.adjacent) {
            if (e.dest.scratch == 1) {
                return true;
            }
            if (e.dest.scratch == 0 && cycleFrom(e.dest)) {
                return true;
            }
        }
        v.scratch = 2;
        return false;
    }

    //Always expand the cheapest unfinished vertex; skip stale queue entries for finished ones
    public double dijkstra(String start, String end) {
        clearAll();
        PriorityQueue<Path> pq = new PriorityQueue<>();
        Vertex s = vertices.get(start);
        s.distance = 0;
        pq.add(new Path(s, 0));
        while (!pq.isEmpty()) {
            Vertex v = pq.remove().dest;
            if (v.scratch == 0) {
                v.scratch = 1;
                for (Edge e : v.adjacent) {
                    double newDistance = v.distance + e.cost;
                    if (newDistance < e.dest.distance) {
                        e.dest.distance = newDistance;
                        e.dest.prev = v;
                        pq.add(new Path(e.dest, newDistance));
                    }
                }
            }
        }
        return vertices.get(end).distance;
    }
}
