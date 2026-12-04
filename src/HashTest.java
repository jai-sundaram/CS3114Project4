import student.TestCase;

/**
 * Tests sfold, quadratic probing, resizing, and deletion.
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class HashTest extends TestCase
{
    /** Start output capture before each test and discard earlier output. */
    public void setUp()
    {
        systemOut().clearHistory();
    }


    /** Check the supplied sfold examples and group boundaries. */
    public void testSfold()
    {
        assertEquals(97, Hash.h("a", 10000));
        assertEquals(98, Hash.h("b", 10000));
        assertEquals(1873, Hash.h("aaaa", 10000));
        assertEquals(9089, Hash.h("aaab", 10000));
        assertEquals(1874, Hash.h("baaa", 10000));
        assertEquals(3794, Hash.h("aaaaaaa", 10000));
        assertEquals(4635, Hash.h("Long Lonesome Blues", 10000));
        assertEquals(4159, Hash.h("Long   Lonesome Blues", 10000));
        assertEquals(4667, Hash.h("long Lonesome Blues", 10000));
        assertEquals(0, Hash.h("", 10));
        assertEquals(0, Hash.h("anything", 1));
    }


    /** Empty tables have no records or printed slots. */
    public void testEmpty()
    {
        // Empty table under test.
        Hash table = new Hash(10);
        assertEquals(0, table.size());
        assertEquals(10, table.capacity());
        assertEquals(-1, table.getNode("missing"));
        assertEquals(-1, table.remove("missing"));
        table.print();
        assertEquals("", systemOut().getHistory());
    }


    /** Collision slots use home plus i squared, including wraparound. */
    public void testQuadraticProbing()
    {
        // All four keys hash to slot seven modulo ten.
        Hash table = new Hash(10);
        assertFalse(table.insert("a", 0));
        assertFalse(table.insert("k", 1));
        assertFalse(table.insert("u", 2));
        assertFalse(table.insert("W", 3));
        table.print();
        assertEquals("1: |u|\n6: |W|\n7: |a|\n8: |k|\n",
            systemOut().getHistory());
        assertEquals(2, table.getNode("u"));
        assertEquals(3, table.getNode("W"));
        assertEquals(-1, table.getNode("A"));
    }


    /** Search and duplicate checks must continue past tombstones. */
    public void testTombstoneChains()
    {
        // Deleted slot precedes surviving colliding keys.
        Hash table = new Hash(10);
        table.insert("a", 0);
        table.insert("k", 1);
        table.insert("u", 2);
        assertEquals(0, table.remove("a"));
        assertEquals(2, table.getNode("u"));
        assertEquals(-1, table.getNode("a"));
        assertFalse(table.insert("u", 99));
        assertEquals(2, table.getNode("u"));
        assertEquals(2, table.size());
        assertFalse(table.insert("W", 3));
        assertEquals(-1, table.remove("missing"));
        table.print();
        assertEquals("1: |u|\n7: |W|\n8: |k|\n",
            systemOut().getHistory());
        assertEquals(3, table.size());
    }


    /** The earliest tombstone is reused; repeated deletion is harmless. */
    public void testFirstTombstone()
    {
        // Two deleted slots in one probe chain.
        Hash table = new Hash(10);
        table.insert("a", 0);
        table.insert("k", 1);
        table.insert("u", 2);
        assertEquals(0, table.remove("a"));
        assertEquals(1, table.remove("k"));
        assertEquals(-1, table.remove("k"));
        table.insert("W", 3);
        table.print();
        assertEquals("1: |u|\n7: |W|\n8: TOMBSTONE\n",
            systemOut().getHistory());
    }


    /** Slot zero is a valid reusable tombstone, even before another one. */
    public void testTombstoneAtZero()
    {
        // All keys start at zero; deleted slots appear at zero and one.
        Hash table = new Hash(10);
        table.insert("d", 0);
        table.insert("n", 1);
        table.insert("x", 2);
        table.remove("d");
        table.remove("n");
        table.insert("P", 3);
        assertEquals(3, table.getNode("P"));
        assertEquals(2, table.getNode("x"));
        table.print();
        assertEquals("0: |P|\n1: TOMBSTONE\n4: |x|\n",
            systemOut().getHistory());
    }


    /** Grow before the next new record after reaching half full. */
    public void testGrowthBoundary()
    {
        // Even initial capacity tests the specified threshold exactly.
        Hash table = new Hash(4);
        assertFalse(table.insert("a", 0));
        assertFalse(table.insert("b", 1));
        assertEquals(4, table.capacity());
        assertFalse(table.insert("a", 99));
        assertEquals(4, table.capacity());
        assertEquals(0, table.getNode("a"));
        assertTrue(table.insert("c", 2));
        assertEquals(8, table.capacity());
        assertEquals(3, table.size());
        assertEquals(1, table.getNode("b"));
        assertEquals(2, table.getNode("c"));
    }


    /** Odd capacities use integer division; size one is also supported. */
    public void testSmallAndOddSizes()
    {
        // Odd table reaches its threshold after two records.
        Hash odd = new Hash(5);
        assertFalse(odd.insert("a", 0));
        assertFalse(odd.insert("b", 1));
        assertTrue(odd.insert("c", 2));
        assertEquals(10, odd.capacity());
        // A single-slot table grows before its first insertion.
        Hash tiny = new Hash(1);
        assertTrue(tiny.insert("a", 0));
        assertEquals(2, tiny.capacity());
        assertEquals(0, tiny.getNode("a"));
        assertTrue(tiny.insert("b", 1));
        assertEquals(4, tiny.capacity());
    }


    /** Rehash live records in their old slot order. */
    public void testRehashOrder()
    {
        // Colliding keys are redistributed in their prior array order.
        Hash table = new Hash(6);
        table.insert("a", 0);
        table.insert("g", 1);
        table.insert("m", 2);
        assertTrue(table.insert("s", 3));
        table.print();
        assertEquals("1: |a|\n2: |m|\n7: |g|\n8: |s|\n",
            systemOut().getHistory());
    }


    /** Deleted keys neither count toward load nor survive a rehash. */
    public void testDeletionAndGrowth()
    {
        // A deleted key leaves a tombstone until growth.
        Hash table = new Hash(4);
        table.insert("a", 0);
        table.insert("b", 1);
        table.remove("a");
        assertFalse(table.insert("c", 2));
        assertTrue(table.insert("d", 3));
        assertEquals(-1, table.getNode("a"));
        assertEquals(1, table.getNode("b"));
        table.print();
        assertEquals("2: |b|\n3: |c|\n4: |d|\n",
            systemOut().getHistory());
    }


    /** Composite table sizes must not cause an endless probe loop. */
    public void testExhaustedProbeSequence()
    {
        // Modulo sixteen, squares reach only four slots from one home.
        Hash table = new Hash(16);
        // Every name hashes to the same home.
        String[] names = { "a", "q", "A", "Q", "!" };
        // Insert enough collisions to exhaust the reachable slots.
        for (int index = 0; index < names.length; index++)
        {
            table.insert(names[index], index);
        }
        assertTrue(table.capacity() > 16);
        assertEquals(5, table.size());
        // All entries must remain reachable after fallback growth.
        for (int index = 0; index < names.length; index++)
        {
            assertEquals(index, table.getNode(names[index]));
        }
    }


    /** A saturated probe chain can still reuse its first tombstone. */
    public void testSaturatedSequenceWithDeletion()
    {
        // Four keys fill the entire reachable sequence modulo sixteen.
        Hash table = new Hash(16);
        table.insert("a", 0);
        table.insert("q", 1);
        table.insert("A", 2);
        table.insert("Q", 3);
        assertEquals(-1, table.getNode("!"));
        assertEquals(1, table.remove("q"));
        assertFalse(table.insert("!", 4));
        assertEquals(16, table.capacity());
        assertEquals(4, table.getNode("!"));
        assertEquals(2, table.getNode("A"));
    }


    /** An empty key must remain distinguishable from a tombstone. */
    public void testEmptyName()
    {
        // Empty name is a live record before deletion.
        Hash table = new Hash(10);
        table.insert("", 0);
        assertEquals(0, table.getNode(""));
        table.print();
        assertEquals("0: ||\n", systemOut().getHistory());
        assertEquals(0, table.remove(""));
        assertEquals(-1, table.getNode(""));
    }


    /** Reject invalid initial table sizes. */
    public void testInvalidCapacity()
    {
        // Invalid capacities on both sides of the zero boundary.
        int[] invalid = { 0, -1 };
        // Current invalid capacity.
        for (int capacity : invalid)
        {
            try
            {
                new Hash(capacity);
                fail("Expected invalid capacity to be rejected");
            }
            catch (IllegalArgumentException exception)
            {
                assertEquals("Hash size must be positive.",
                    exception.getMessage());
            }
        }
    }


    /** Repeated growth, deletion, and reinsertion preserve all mappings. */
    public void testManyRecords()
    {
        // Number of generated records.
        final int records = 300;
        // Small initial table to force several growth operations.
        Hash table = new Hash(3);
        // Current new mapping.
        for (int index = 0; index < records; index++)
        {
            table.insert("record " + index, index);
        }
        // Remove alternating entries after growth.
        for (int index = 0; index < records; index += 2)
        {
            assertEquals(index, table.remove("record " + index));
        }
        assertEquals(records / 2, table.size());
        // Check survivors and reinsert missing keys with different values.
        for (int index = 0; index < records; index++)
        {
            assertEquals(index % 2 == 0 ? -1 : index,
                table.getNode("record " + index));
            table.insert("record " + index, records + index);
        }
        // Duplicates keep old values; reinserted keys receive new ones.
        for (int index = 0; index < records; index++)
        {
            assertEquals(index % 2 == 0 ? records + index : index,
                table.getNode("record " + index));
        }
        assertEquals(records, table.size());
    }
}
