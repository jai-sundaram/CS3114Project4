import student.TestCase;

/**
 * Tests edges, deletion, vertex reuse, and component statistics.
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class GraphTest extends TestCase
{
    /** Empty and singleton graphs have the expected statistics. */
    public void testEmptyAndSingleton()
    {
        // Graph with room for just its first vertex.
        Graph graph = new Graph(1);
        checkStatistics(graph, 0, 0);
        assertEquals(0, graph.size());
        assertEquals(0, graph.addNode());
        assertEquals(1, graph.size());
        checkStatistics(graph, 1, 1);
        assertFalse(graph.hasEdge(1, 0));
        assertFalse(graph.hasEdge(0, 1));
        assertFalse(graph.addEdge(1, 0));
        assertFalse(graph.removeNode(1));
        assertTrue(graph.removeNode(0));
        checkStatistics(graph, 0, 0);
        assertFalse(graph.removeNode(0));
        assertEquals(0, graph.size());
    }


    /** Links are symmetric and duplicate links do not change connectivity. */
    public void testEdgesAndComponents()
    {
        // Two separate edges will be joined by a bridge.
        Graph graph = new Graph(1);
        // Allocate four vertices, forcing multiple expansions.
        for (int node = 0; node < 4; node++)
        {
            assertEquals(node, graph.addNode());
        }
        checkStatistics(graph, 4, 1);
        assertTrue(graph.addEdge(0, 1));
        assertTrue(graph.hasEdge(0, 1));
        assertTrue(graph.hasEdge(1, 0));
        assertFalse(graph.hasEdge(0, 2));
        assertFalse(graph.addEdge(1, 0));
        assertFalse(graph.addEdge(0, 1));
        assertTrue(graph.addEdge(2, 3));
        checkStatistics(graph, 2, 2);
        assertTrue(graph.addEdge(1, 2));
        checkStatistics(graph, 1, 4);
        assertTrue(graph.addEdge(0, 3));
        checkStatistics(graph, 1, 4);
    }


    /** Removing a center leaves neighbors active and recycles its number. */
    public void testDeleteCenterAndReuse()
    {
        // Star whose center removal leaves three isolated neighbors.
        Graph graph = new Graph(2);
        // Allocate the center and neighbors.
        for (int node = 0; node < 4; node++)
        {
            graph.addNode();
        }
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(0, 3);
        checkStatistics(graph, 1, 4);
        assertTrue(graph.removeNode(0));
        assertEquals(3, graph.size());
        checkStatistics(graph, 3, 1);
        assertFalse(graph.hasEdge(1, 0));
        assertFalse(graph.hasEdge(2, 0));
        assertFalse(graph.hasEdge(3, 0));
        assertEquals(0, graph.addNode());
        checkStatistics(graph, 4, 1);
        graph.addEdge(0, 1);
        checkStatistics(graph, 3, 2);
        graph.removeNode(1);
        graph.removeNode(2);
        assertEquals(2, graph.addNode());
        assertEquals(1, graph.addNode());
        assertEquals(4, graph.addNode());
        assertEquals(5, graph.size());
        checkStatistics(graph, 5, 1);
    }


    /** Remove reverse neighbor links at the middle, tail, and head. */
    public void testDeleteNeighborPositions()
    {
        // Neighbor list at zero will be 3 -> 2 -> 1.
        Graph graph = new Graph(4);
        // Allocate the four vertices.
        for (int node = 0; node < 4; node++)
        {
            graph.addNode();
        }
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(0, 3);
        graph.removeNode(2);
        assertTrue(graph.hasEdge(0, 1));
        assertTrue(graph.hasEdge(0, 3));
        assertFalse(graph.hasEdge(0, 2));
        checkStatistics(graph, 1, 3);
        graph.removeNode(1);
        assertTrue(graph.hasEdge(0, 3));
        assertFalse(graph.hasEdge(0, 1));
        graph.removeNode(3);
        assertFalse(graph.hasEdge(0, 3));
        checkStatistics(graph, 1, 1);
    }


    /** Bounds, deleted endpoints, and self-loops are handled. */
    public void testInvalidNodesAndSelfLoop()
    {
        // Two-slot graph with one active vertex initially.
        Graph graph = new Graph(2);
        graph.addNode();
        assertFalse(graph.hasEdge(-1, 0));
        assertFalse(graph.hasEdge(0, -1));
        assertFalse(graph.hasEdge(1, 0));
        assertFalse(graph.hasEdge(0, 1));
        assertFalse(graph.addEdge(-1, 0));
        assertFalse(graph.addEdge(0, -1));
        assertFalse(graph.addEdge(1, 0));
        assertFalse(graph.addEdge(0, 1));
        assertFalse(graph.removeNode(-1));
        assertFalse(graph.removeNode(1));
        assertTrue(graph.addEdge(0, 0));
        assertTrue(graph.hasEdge(0, 0));
        assertFalse(graph.addEdge(0, 0));
        checkStatistics(graph, 1, 1);
        assertTrue(graph.removeNode(0));
        checkStatistics(graph, 0, 0);
        graph.addNode();
        graph.addNode();
        graph.removeNode(0);
        assertFalse(graph.hasEdge(0, 1));
        assertFalse(graph.hasEdge(1, 0));
        assertFalse(graph.addEdge(0, 1));
        assertFalse(graph.addEdge(1, 0));
    }


    /** Removing a bridge vertex splits a larger component. */
    public void testBridgeDeletion()
    {
        // Five-vertex path plus a separate isolated vertex.
        Graph graph = new Graph(6);
        // Allocate all six vertices.
        for (int node = 0; node < 6; node++)
        {
            graph.addNode();
        }
        // Link consecutive path vertices.
        for (int node = 0; node < 4; node++)
        {
            graph.addEdge(node, node + 1);
        }
        checkStatistics(graph, 2, 5);
        graph.removeNode(2);
        checkStatistics(graph, 3, 2);
        graph.removeNode(5);
        checkStatistics(graph, 2, 2);
    }


    /** Invalid capacities are rejected. */
    public void testInvalidCapacity()
    {
        // Both invalid boundary values.
        int[] invalid = { 0, -1 };
        // Capacity currently being tested.
        for (int capacity : invalid)
        {
            try
            {
                new Graph(capacity);
                fail("Expected invalid capacity to be rejected");
            }
            catch (IllegalArgumentException exception)
            {
                assertEquals("Graph size must be positive.",
                    exception.getMessage());
            }
        }
    }


    /**
     * Check statistics twice to catch accidental changes during analysis.
     * @param graph graph under test
     * @param count expected component count
     * @param largest expected maximum size
     */
    private void checkStatistics(Graph graph, int count, int largest)
    {
        // Result of a fresh Union/Find analysis.
        int[] statistics = graph.statistics();
        assertEquals(count, statistics[Graph.COMPONENT_COUNT]);
        assertEquals(largest, statistics[Graph.LARGEST_SIZE]);
        assertEquals(count, graph.statistics()[Graph.COMPONENT_COUNT]);
    }
}
