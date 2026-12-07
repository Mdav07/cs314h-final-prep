import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

public class GraphTest {

    // A->B, A->C, B->D, C->E, D->F
    private static Graph tree() {
        Graph g = new Graph();
        g.addEdge("A", "B");
        g.addEdge("A", "C");
        g.addEdge("B", "D");
        g.addEdge("C", "E");
        g.addEdge("D", "F");
        return g;
    }

    // The undirected picture from the practice exam: A-B, A-C, B-C, C-D
    private static Graph examGraph() {
        Graph g = new Graph();
        g.addUndirectedEdge("A", "B");
        g.addUndirectedEdge("A", "C");
        g.addUndirectedEdge("B", "C");
        g.addUndirectedEdge("C", "D");
        return g;
    }

    @Test
    void bfsOrder() {
        assertEquals(Arrays.asList("A", "B", "C", "D", "E", "F"), tree().bfsOrder("A"));
        assertEquals(Arrays.asList("C", "E"), tree().bfsOrder("C"));
        assertEquals(Arrays.asList("A", "B", "C", "D"), examGraph().bfsOrder("A"));
        assertEquals(Arrays.asList("D", "C", "A", "B"), examGraph().bfsOrder("D"));
    }

    @Test
    void bfsDoesNotRepeatVertices() {
        Graph g = examGraph();
        g.addUndirectedEdge("B", "D");
        assertEquals(Arrays.asList("A", "B", "C", "D"), g.bfsOrder("A"));
    }

    @Test
    void edgesInShortestPath() {
        Graph g = tree();
        assertEquals(0, g.edgesInShortestPath("A", "A"));
        assertEquals(1, g.edgesInShortestPath("A", "C"));
        assertEquals(3, g.edgesInShortestPath("A", "F"));
        assertEquals(-1, g.edgesInShortestPath("C", "A"), "edges only go one way");
        assertEquals(2, examGraph().edgesInShortestPath("A", "D"));
        assertEquals(2, examGraph().edgesInShortestPath("B", "D"));
    }

    @Test
    void shortestPathIsNotTheFirstPathDfsWouldFind() {
        Graph g = new Graph();
        g.addEdge("S", "A");
        g.addEdge("A", "B");
        g.addEdge("B", "T");
        g.addEdge("S", "T");
        assertEquals(1, g.edgesInShortestPath("S", "T"));
    }

    @Test
    void dfsOrder() {
        assertEquals(Arrays.asList("A", "B", "D", "F", "C", "E"), tree().dfsOrder("A"));
        assertEquals(Arrays.asList("A", "B", "C", "D"), examGraph().dfsOrder("A"));
        assertEquals(Arrays.asList("D", "C", "A", "B"), examGraph().dfsOrder("D"));
    }

    @Test
    void methodsCanBeCalledRepeatedly() {
        Graph g = tree();
        g.dfsOrder("A");
        assertEquals(Arrays.asList("A", "B", "C", "D", "E", "F"), g.bfsOrder("A"), "did you call clearAll()?");
        assertEquals(Arrays.asList("A", "B", "D", "F", "C", "E"), g.dfsOrder("A"), "did you call clearAll()?");
    }

    @Test
    void countSimplePaths() {
        assertEquals(2, examGraph().countSimplePaths("A", "D"));
        assertEquals(2, examGraph().countSimplePaths("A", "B"), "A B  and  A C B");
        assertEquals(1, examGraph().countSimplePaths("A", "A"), "the zero-edge path");
        assertEquals(1, tree().countSimplePaths("A", "F"));
        assertEquals(0, tree().countSimplePaths("F", "A"));
    }

    @Test
    void countSimplePathsCompleteGraph() {
        // In a complete graph on 5 vertices there are 1 + 3 + 6 + 6 = 16 simple paths between two vertices.
        Graph g = new Graph();
        String[] names = {"A", "B", "C", "D", "E"};
        for (int i = 0; i < names.length; i++) {
            for (int j = i + 1; j < names.length; j++) {
                g.addUndirectedEdge(names[i], names[j]);
            }
        }
        assertEquals(16, g.countSimplePaths("A", "E"));
        assertEquals(16, g.countSimplePaths("A", "E"), "second call should give the same answer");
    }

    @Test
    void hasCycle() {
        Graph line = new Graph();
        line.addEdge("A", "B");
        line.addEdge("B", "C");
        assertFalse(line.hasCycle());
        line.addEdge("C", "A");
        assertTrue(line.hasCycle());
    }

    @Test
    void diamondIsNotACycle() {
        Graph g = new Graph();
        g.addEdge("A", "B");
        g.addEdge("A", "C");
        g.addEdge("B", "D");
        g.addEdge("C", "D");
        assertFalse(g.hasCycle());
    }

    @Test
    void cycleInDisconnectedPart() {
        Graph g = new Graph();
        g.addEdge("A", "B");
        g.addEdge("X", "Y");
        g.addEdge("Y", "Z");
        g.addEdge("Z", "Y");
        assertTrue(g.hasCycle());
        Graph self = new Graph();
        self.addEdge("A", "A");
        assertTrue(self.hasCycle(), "a self loop is a cycle");
        assertFalse(new Graph().hasCycle());
    }

    private static Graph weighted() {
        Graph g = new Graph();
        g.addEdge("A", "B", 4);
        g.addEdge("A", "C", 1);
        g.addEdge("C", "B", 2);
        g.addEdge("B", "D", 1);
        g.addEdge("C", "D", 5);
        g.addVertex("Z");
        return g;
    }

    @Test
    void dijkstra() {
        Graph g = weighted();
        assertEquals(0.0, g.dijkstra("A", "A"));
        assertEquals(1.0, g.dijkstra("A", "C"));
        assertEquals(3.0, g.dijkstra("A", "B"), "A C B beats A B");
        assertEquals(4.0, g.dijkstra("A", "D"), "A C B D beats A C D");
        assertEquals(Graph.INFINITY, g.dijkstra("A", "Z"));
        assertEquals(Graph.INFINITY, g.dijkstra("D", "A"));
    }

    @Test
    void dijkstraFewerEdgesIsNotAlwaysCheaper() {
        Graph g = new Graph();
        g.addEdge("S", "T", 10);
        g.addEdge("S", "A", 1);
        g.addEdge("A", "B", 1);
        g.addEdge("B", "C", 1);
        g.addEdge("C", "T", 1);
        assertEquals(4.0, g.dijkstra("S", "T"));
        assertEquals(1, g.edgesInShortestPath("S", "T"));
    }
}
