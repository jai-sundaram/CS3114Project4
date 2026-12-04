/**
 * Extensible closed hash table mapping names to graph node numbers.
 *
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */

public class Hash
{
    /** Number of characters in a complete sfold group. */
    private static final int GROUP_SIZE = 4;
    /** Multiplier for each successive character in a group. */
    private static final int CHARACTER_BASE = 256;
    /** Factor used for growth and the load threshold. */
    private static final int GROWTH_FACTOR = 2;
    /** Marker that preserves probe paths after deletion. */
    private static final Entry TOMBSTONE = new Entry("", -1);
    /** Slots containing live entries, tombstones, or null. */
    private Entry[] table;
    /** Number of live records. */
    private int size;

    /**
     * Create an empty table.
     * @param capacity initial number of slots, at least one
     */
    public Hash(int capacity)
    {
        if (capacity < 1)
        {
            throw new IllegalArgumentException("Hash size must be positive.");
        }
        table = new Entry[capacity];
    }


    /**
     * Look up a graph node.
     * @param name exact, case-sensitive key
     * @return node number, or -1 if absent
     */
    public int getNode(String name)
    {
        // Matching slot, or the insertion location if the name is absent.
        int slot = findSlot(name);
        if (slot < 0 || table[slot] == null || table[slot] == TOMBSTONE)
        {
            return -1;
        }
        return table[slot].node;
    }


    /**
     * Insert a name if absent, growing before insertion at half full.
     * @param name key to insert
     * @param node associated graph node
     * @return true if the table grew
     */
    public boolean insert(String name, int node)
    {
        if (getNode(name) >= 0)
        {
            return false;
        }
        // Original capacity lets the caller report any growth.
        int oldCapacity = table.length;
        if (size >= table.length / GROWTH_FACTOR)
        {
            grow();
        }
        // Quadratic probes may not reach every slot for composite sizes.
        int slot = findSlot(name);
        while (slot < 0)
        {
            grow();
            slot = findSlot(name);
        }
        table[slot] = new Entry(name, node);
        size++;
        return table.length != oldCapacity;
    }


    /**
     * Delete a name while preserving other entries' probe chains.
     * @param name key to remove
     * @return removed node number, or -1 if absent
     */
    public int remove(String name)
    {
        // Node associated with the record being removed.
        int node = getNode(name);
        if (node >= 0)
        {
            table[findSlot(name)] = TOMBSTONE;
            size--;
        }
        return node;
    }


    /** @return number of live records */
    public int size()
    {
        return size;
    }


    /** @return number of slots */
    public int capacity()
    {
        return table.length;
    }


    /** Print occupied slots and tombstones in slot order. */
    public void print()
    {
        // Current slot in the backing array.
        for (int slot = 0; slot < table.length; slot++)
        {
            if (table[slot] == TOMBSTONE)
            {
                System.out.println(slot + ": TOMBSTONE");
            }
            else if (table[slot] != null)
            {
                System.out.println(slot + ": |" + table[slot].name + "|");
            }
        }
    }


    /**
     * Search the entire bounded probe sequence, remembering its first hole.
     * @param name key to locate
     * @return matching slot, first available slot, or -1 if unreachable
     */
    private int findSlot(String name)
    {
        // Starting slot for the quadratic sequence.
        int home = h(name, table.length);
        // First deleted slot available for reuse.
        int deleted = -1;
        // Probe number; long arithmetic prevents overflow when squaring.
        for (int probe = 0; probe < table.length; probe++)
        {
            // Current quadratic-probe slot.
            int slot = (int)((home + (long)probe * probe) % table.length);
            if (table[slot] == null)
            {
                return deleted >= 0 ? deleted : slot;
            }
            if (table[slot] == TOMBSTONE)
            {
                if (deleted < 0)
                {
                    deleted = slot;
                }
            }
            else if (table[slot].name.equals(name))
            {
                return slot;
            }
        }
        return deleted;
    }


    /** Rehash live records in their old slot order, dropping tombstones. */
    private void grow()
    {
        // Entries to rehash; retain these if another growth is needed.
        Entry[] oldTable = table;
        // Candidate capacity for the replacement array.
        int capacity = table.length;
        // Whether all live entries fit the new probe sequences.
        boolean complete;
        do
        {
            capacity *= GROWTH_FACTOR;
            table = new Entry[capacity];
            complete = true;
            // Current entry from the old array, visited in slot order.
            for (Entry entry : oldTable)
            {
                if (entry != null && entry != TOMBSTONE)
                {
                    // Destination in the replacement table.
                    int slot = findSlot(entry.name);
                    if (slot < 0)
                    {
                        complete = false;
                        break;
                    }
                    table[slot] = entry;
                }
            }
        }
        while (!complete);
    }


    /** A name and its corresponding graph node. */
    private static class Entry
    {
        /** Exact key. */
        private final String name;
        /** Corresponding graph vertex number. */
        private final int node;

        /**
         * Store one mapping.
         * @param name key
         * @param node graph vertex
         */
        Entry(String name, int node)
        {
            this.name = name;
            this.node = node;
        }
    }

    /**
     * Compute the hash function
     * @param s
     *      The string that we are hashing
     * @param length
     *      Length of the hash table (needed because this method is static)
     * @return
     *      The hash function value (the home slot in the table for this key)
     */
    public static int h(String s, int length)
    {
        // Number of complete four-character groups.
        int intLength = s.length() / GROUP_SIZE;
        // Sum of all folded character groups.
        long sum = 0;
        // Current complete group.
        for (int j = 0; j < intLength; j++)
        {
            // Characters in this group.
            char[] c = s.substring(j * GROUP_SIZE,
                (j * GROUP_SIZE) + GROUP_SIZE).toCharArray();
            // Positional multiplier for the next character.
            long mult = 1;
            // Current character within the group.
            for (int k = 0; k < c.length; k++)
            {
                sum += c[k] * mult;
                mult *= CHARACTER_BASE;
            }
        }

        // Remaining characters after the last complete group.
        char[] c = s.substring(intLength * GROUP_SIZE).toCharArray();
        // Positional multiplier for the remaining characters.
        long mult = 1;
        // Current remaining character.
        for (int k = 0; k < c.length; k++)
        {
            sum += c[k] * mult;
            mult *= CHARACTER_BASE;
        }

        return (int)(Math.abs(sum) % length);
    }
}
