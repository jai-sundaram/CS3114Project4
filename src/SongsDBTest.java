import student.TestCase;

/**
 * Tests command output and coordination between the tables and graph.
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class SongsDBTest extends TestCase
{
    /** Start capture before processing any commands. */
    public void setUp()
    {
        systemOut().clearHistory();
    }


    /** Empty prints and unsuccessful removals use the specified messages. */
    public void testEmptyDatabase()
    {
        // Empty database under test.
        SongsDB database = new SongsDB(10);
        database.process("print artist");
        database.process("print song");
        database.process("print graph");
        database.process("remove artist Missing Artist");
        database.process("remove song Missing Song");
        assertEquals("total artists: 0\ntotal songs: 0\n"
            + "There are 0 connected components\n"
            + "The largest connected component has 0 elements\n"
            + "|Missing Artist| does not exist in the Artist database.\n"
            + "|Missing Song| does not exist in the Song database.\n",
            systemOut().getHistory());
    }


    /** Identical text can name two different vertices in separate tables. */
    public void testSameNameAndDuplicate()
    {
        // Half-full tables must not grow when a duplicate is inserted.
        SongsDB database = new SongsDB(2);
        database.process("insert Same<SEP>Same");
        database.process("insert Same<SEP>Same");
        database.process("print graph");
        assertEquals("|Same| is added to the Artist database.\n"
            + "|Same| is added to the Song database.\n"
            + "|Same<SEP>Same| duplicates a record already in the database.\n"
            + "There are 1 connected components\n"
            + "The largest connected component has 2 elements\n",
            systemOut().getHistory());
    }


    /** Adding a new edge between existing names silently joins components. */
    public void testJoinExistingNames()
    {
        // Two independent artist-song pairs.
        SongsDB database = new SongsDB(10);
        database.insert("A", "X");
        database.insert("B", "Y");
        systemOut().clearHistory();
        database.print("graph");
        database.insert("A", "Y");
        database.print("graph");
        database.insert("B", "X");
        database.insert("A", "Y");
        assertEquals("There are 2 connected components\n"
            + "The largest connected component has 2 elements\n"
            + "There are 1 connected components\n"
            + "The largest connected component has 4 elements\n"
            + "|A<SEP>Y| duplicates a record already in the database.\n",
            systemOut().getHistory());
    }


    /** Each table grows independently, before announcing its new record. */
    public void testIndependentGrowth()
    {
        // Capacity two causes growth when adding each second distinct name.
        SongsDB database = new SongsDB(2);
        database.insert("A", "X");
        systemOut().clearHistory();
        database.insert("B", "X");
        database.insert("B", "Y");
        database.insert("C", "Z");
        assertEquals("Artist hash table size doubled.\n"
            + "|B| is added to the Artist database.\n"
            + "Song hash table size doubled.\n"
            + "|Y| is added to the Song database.\n"
            + "Artist hash table size doubled.\n"
            + "|C| is added to the Artist database.\n"
            + "Song hash table size doubled.\n"
            + "|Z| is added to the Song database.\n",
            systemOut().getHistory());
    }


    /** Removal affects only the requested table and leaves isolated names. */
    public void testRemoveAndReinsert()
    {
        // Shared song makes artist removal leave one live relationship.
        SongsDB database = new SongsDB(10);
        database.insert("A", "X");
        database.insert("B", "X");
        systemOut().clearHistory();
        database.remove("artist", "A");
        database.print("graph");
        database.remove("song", "X");
        database.print("graph");
        database.remove("song", "X");
        database.insert("A", "X");
        database.print("graph");
        assertEquals("|A| is removed from the Artist database.\n"
            + "There are 1 connected components\n"
            + "The largest connected component has 2 elements\n"
            + "|X| is removed from the Song database.\n"
            + "There are 1 connected components\n"
            + "The largest connected component has 1 elements\n"
            + "|X| does not exist in the Song database.\n"
            + "|A| is added to the Artist database.\n"
            + "|X| is added to the Song database.\n"
            + "There are 2 connected components\n"
            + "The largest connected component has 2 elements\n",
            systemOut().getHistory());
    }


    /** Both removal types preserve the other table's identical key. */
    public void testRemoveSameName()
    {
        // Identical names still represent an artist and a song separately.
        SongsDB database = new SongsDB(10);
        database.insert("Same", "Same");
        systemOut().clearHistory();
        database.remove("artist", "Same");
        database.print("song");
        database.remove("song", "Same");
        database.print("graph");
        assertEquals("|Same| is removed from the Artist database.\n"
            + "5: |Same|\ntotal songs: 1\n"
            + "|Same| is removed from the Song database.\n"
            + "There are 0 connected components\n"
            + "The largest connected component has 0 elements\n",
            systemOut().getHistory());
    }


    /** A song can reuse vertex zero after the original artist is removed. */
    public void testSongReusesZero()
    {
        // Removing the first artist frees vertex zero for a new song.
        SongsDB database = new SongsDB(10);
        database.insert("A", "X");
        database.insert("B", "X");
        database.remove("artist", "A");
        database.insert("B", "Y");
        systemOut().clearHistory();
        database.insert("C", "Y");
        database.print("graph");
        database.insert("B", "Y");
        assertEquals("|C| is added to the Artist database.\n"
            + "There are 1 connected components\n"
            + "The largest connected component has 4 elements\n"
            + "|B<SEP>Y| duplicates a record already in the database.\n",
            systemOut().getHistory());
    }


    /** Empty names still have distinct artist and song vertices. */
    public void testEmptyNames()
    {
        // Empty text is preserved consistently by command parsing.
        SongsDB database = new SongsDB(10);
        database.process("insert <SEP>");
        database.process("insert <SEP>");
        database.process("remove artist ");
        database.process("remove song ");
        database.print("graph");
        assertEquals("|| is added to the Artist database.\n"
            + "|| is added to the Song database.\n"
            + "|<SEP>| duplicates a record already in the database.\n"
            + "|| is removed from the Artist database.\n"
            + "|| is removed from the Song database.\n"
            + "There are 0 connected components\n"
            + "The largest connected component has 0 elements\n",
            systemOut().getHistory());
    }


    /** Keep internal spaces, punctuation, Unicode, and case intact. */
    public void testExactNames()
    {
        // Distinct names must not be trimmed or normalized.
        SongsDB database = new SongsDB(10);
        database.process("insert Ma  Rainey<SEP>It's My Song");
        database.process("insert ma  rainey<SEP>It's My Song");
        database.process("insert Björk<SEP>Song  Title");
        systemOut().clearHistory();
        database.process("remove artist Ma Rainey");
        database.process("remove song It's my Song");
        database.process("insert Ma  Rainey<SEP>It's My Song");
        database.print("graph");
        assertEquals("|Ma Rainey| does not exist in the Artist database.\n"
            + "|It's my Song| does not exist in the Song database.\n"
            + "|Ma  Rainey<SEP>It's My Song| duplicates a record already "
            + "in the database.\n"
            + "There are 2 connected components\n"
            + "The largest connected component has 3 elements\n",
            systemOut().getHistory());
    }


    /** Artist and song prints show slot order, totals, and tombstones. */
    public void testTablePrints()
    {
        // Single-character keys have easily verified sfold slots.
        SongsDB database = new SongsDB(10);
        database.insert("a", "b");
        database.insert("k", "l");
        database.remove("song", "b");
        systemOut().clearHistory();
        database.print("artist");
        database.print("song");
        assertEquals("7: |a|\n8: |k|\ntotal artists: 2\n"
            + "8: TOMBSTONE\n9: |l|\ntotal songs: 1\n",
            systemOut().getHistory());
    }


    /** Report malformed or unknown commands without changing the database. */
    public void testInvalidCommands()
    {
        // Database remains empty despite all the invalid commands.
        SongsDB database = new SongsDB(10);
        database.process("unknown");
        database.process("unknown data");
        database.process("insert missing separator");
        database.process("remove artist");
        database.process("remove album Name");
        database.process("print album");
        database.print("graph");
        assertEquals("Unrecognized command: unknown\n"
            + "Unrecognized command: unknown data\n"
            + "Invalid insert command: insert missing separator\n"
            + "Invalid remove command: remove artist\n"
            + "Unknown database: album\nUnknown database: album\n"
            + "There are 0 connected components\n"
            + "The largest connected component has 0 elements\n",
            systemOut().getHistory());
    }
}
