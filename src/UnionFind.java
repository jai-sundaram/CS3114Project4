/**
 * Disjoint sets with path compression and union by component size.
 *
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class UnionFind
{
    /** Parent of each element; roots point to themselves. */
    private final int[] parent;
    /** Component sizes, meaningful only at roots. */
    private final int[] sizes;

    /**
     * Initially place every element in its own set.
     * @param count number of elements
     */
    public UnionFind(int count)
    {
        parent = new int[count];
        sizes = new int[count];
        // Element being initialized.
        for (int element = 0; element < count; element++)
        {
            parent[element] = element;
            sizes[element] = 1;
        }
    }


    /**
     * Find a representative, compressing the path along the way.
     * @param element member to look up
     * @return root of its set
     */
    public int find(int element)
    {
        if (parent[element] != element)
        {
            parent[element] = find(parent[element]);
        }
        return parent[element];
    }


    /**
     * Join two sets, attaching the smaller one to the larger one.
     * @param first first member
     * @param second second member
     */
    public void union(int first, int second)
    {
        // Representatives of the sets to join.
        int firstRoot = find(first);
        int secondRoot = find(second);
        if (firstRoot == secondRoot)
        {
            return;
        }
        if (sizes[firstRoot] < sizes[secondRoot])
        {
            // Temporary root for swapping the representatives.
            int temporary = firstRoot;
            firstRoot = secondRoot;
            secondRoot = temporary;
        }
        parent[secondRoot] = firstRoot;
        sizes[firstRoot] += sizes[secondRoot];
    }


    /**
     * Get a member's component size.
     * @param element member of the component
     * @return number of members
     */
    public int size(int element)
    {
        return sizes[find(element)];
    }
}
