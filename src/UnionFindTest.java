import student.TestCase;

/**
 * Tests merging, root lookup, component sizes, and redundant unions.
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class UnionFindTest extends TestCase
{
    /** New elements start in separate singleton sets. */
    public void testSingletons()
    {
        // Independent elements under test.
        UnionFind sets = new UnionFind(4);
        // Element whose initial representative and size are checked.
        for (int element = 0; element < 4; element++)
        {
            assertEquals(element, sets.find(element));
            assertEquals(1, sets.size(element));
        }
        assertNotNull(new UnionFind(0));
    }


    /** Merge both size orderings and traverse a path deeper than one. */
    public void testMergesAndCompression()
    {
        // Disjoint pairs will be merged into one larger set.
        UnionFind sets = new UnionFind(8);
        sets.union(0, 1);
        sets.union(2, 3);
        sets.union(0, 2);
        assertEquals(0, sets.find(3));
        assertEquals(0, sets.find(3));
        assertEquals(4, sets.size(1));
        sets.union(4, 3);
        assertEquals(0, sets.find(4));
        assertEquals(5, sets.size(4));
        sets.union(5, 6);
        sets.union(0, 5);
        assertEquals(7, sets.size(6));
        assertEquals(1, sets.size(7));
        sets.union(1, 6);
        sets.union(3, 3);
        assertEquals(7, sets.size(3));
        assertFalse(sets.find(7) == sets.find(0));
    }
}
