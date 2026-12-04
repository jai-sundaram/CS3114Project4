/**
 * Undirected adjacency-list graph with reusable vertex numbers.
 *
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class Graph
{
    /** Factor used when the vertex array fills. */
    private static final int GROWTH_FACTOR = 2;
    /** Index of the component count in a statistics result. */
    public static final int COMPONENT_COUNT = 0;
    /** Index of the largest size in a statistics result. */
    public static final int LARGEST_SIZE = 1;
    /** Vertex slots; a null slot is not part of the graph. */
    private Vertex[] vertices;
    /** Next unused vertex number beyond all allocated slots. */
    private int nextUnused;
    /** Head of a linked stack of deleted vertex numbers. */
    private int freeHead = -1;
    /** Links between deleted vertex numbers. */
    private int[] freeNext;
    /** Number of active vertices. */
    private int size;

    /**
     * Create a graph with room for the initial vertices.
     * @param capacity initial number of slots, at least one
     */
    public Graph(int capacity)
    {
        if (capacity < 1)
        {
            throw new IllegalArgumentException("Graph size must be positive.");
        }
        vertices = new Vertex[capacity];
        freeNext = new int[capacity];
    }


    /** @return the number assigned to a new, isolated vertex */
    public int addNode()
    {
        // Recycled or newly allocated vertex number.
        int node;
        if (freeHead >= 0)
        {
            node = freeHead;
            freeHead = freeNext[node];
        }
        else
        {
            if (nextUnused == vertices.length)
            {
                // Expanded vertex and free-list arrays.
                Vertex[] expanded = new Vertex[vertices.length * GROWTH_FACTOR];
                int[] expandedFree = new int[expanded.length];
                System.arraycopy(vertices, 0, expanded, 0, vertices.length);
                System.arraycopy(freeNext, 0, expandedFree, 0, freeNext.length);
                vertices = expanded;
                freeNext = expandedFree;
            }
            node = nextUnused++;
        }
        vertices[node] = new Vertex();
        size++;
        return node;
    }


    /**
     * Determine whether an edge is already present.
     * @param first first vertex
     * @param second second vertex
     * @return true if the two active vertices are adjacent
     */
    public boolean hasEdge(int first, int second)
    {
        if (!isActive(first) || !isActive(second))
        {
            return false;
        }
        // Current neighbor of the first vertex.
        for (Edge edge = vertices[first].head; edge != null; edge = edge.next)
        {
            if (edge.node == second)
            {
                return true;
            }
        }
        return false;
    }


    /**
     * Add one undirected edge, ignoring duplicates or inactive endpoints.
     * @param first first vertex
     * @param second second vertex
     * @return true if an edge was added
     */
    public boolean addEdge(int first, int second)
    {
        if (!isActive(first) || !isActive(second) || hasEdge(first, second))
        {
            return false;
        }
        vertices[first].head = new Edge(second, vertices[first].head);
        if (first != second)
        {
            vertices[second].head = new Edge(first, vertices[second].head);
        }
        return true;
    }


    /**
     * Delete a vertex and all incident edges, leaving neighbors active.
     * @param node vertex to delete
     * @return true if an active vertex was removed
     */
    public boolean removeNode(int node)
    {
        if (!isActive(node))
        {
            return false;
        }
        // Current incident edge, whose reverse link must be removed.
        for (Edge edge = vertices[node].head; edge != null; edge = edge.next)
        {
            removeNeighbor(edge.node, node);
        }
        vertices[node] = null;
        freeNext[node] = freeHead;
        freeHead = node;
        size--;
        return true;
    }


    /** @return number of active vertices */
    public int size()
    {
        return size;
    }


    /**
     * Recompute connectivity so deletions can split components correctly.
     * @return component count followed by largest component size
     */
    public int[] statistics()
    {
        // Temporary disjoint sets rebuilt for the current graph.
        UnionFind sets = new UnionFind(nextUnused);
        // Active vertex whose neighbors are being joined.
        for (int node = 0; node < nextUnused; node++)
        {
            if (vertices[node] != null)
            {
                // Neighbor currently being joined to this vertex.
                for (Edge edge = vertices[node].head; edge != null;
                    edge = edge.next)
                {
                    sets.union(node, edge.node);
                }
            }
        }
        // Count and maximum size of active connected components.
        int components = 0;
        int largest = 0;
        // Candidate component root; deleted vertices are excluded.
        for (int node = 0; node < nextUnused; node++)
        {
            if (vertices[node] != null && sets.find(node) == node)
            {
                components++;
                largest = Math.max(largest, sets.size(node));
            }
        }
        return new int[] { components, largest };
    }


    /**
     * Check bounds and whether a slot is active.
     * @param node candidate vertex
     * @return true for an active vertex
     */
    private boolean isActive(int node)
    {
        return node >= 0 && node < nextUnused && vertices[node] != null;
    }


    /**
     * Remove a directed neighbor link from an adjacency list.
     * @param from vertex owning the list
     * @param target neighbor to remove
     */
    private void removeNeighbor(int from, int target)
    {
        // Previous and current links in the neighbor list.
        Edge previous = null;
        Edge current = vertices[from].head;
        while (current != null)
        {
            if (current.node == target)
            {
                if (previous == null)
                {
                    vertices[from].head = current.next;
                }
                else
                {
                    previous.next = current.next;
                }
                return;
            }
            previous = current;
            current = current.next;
        }
    }


    /** One active vertex and the head of its adjacency list. */
    private static class Vertex
    {
        /** First neighbor, or null for an isolated vertex. */
        private Edge head;
    }


    /** One link in an adjacency list. */
    private static class Edge
    {
        /** Neighbor's vertex number. */
        private final int node;
        /** Next neighbor link. */
        private Edge next;

        /**
         * Create a neighbor link.
         * @param node neighboring vertex
         * @param next following link
         */
        Edge(int node, Edge next)
        {
            this.node = node;
            this.next = next;
        }
    }
}
