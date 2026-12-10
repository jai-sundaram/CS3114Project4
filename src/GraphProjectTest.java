import student.TestCase;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Tests command-file execution and command-line validation.
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class GraphProjectTest extends TestCase
{
    /** Start output capture before each test and discard earlier output. */
    public void setUp()
    {
        systemOut().clearHistory();
    }


    /** The entry-point class can be constructed. */
    public void testQInit()
    {
        assertNotNull(new GraphProject());
    }


    /**
     * Compare the instructor's sample commands and output entirely in memory.
     * @throws IOException if reading the command text fails
     */
    public void testSampleIO() throws IOException
    {
        // Exact sample input, embedded so the test needs no external files.
        String commands =
            "remove song When Summer's Through\n"
            + "print song\n"
            + "print artist\n"
            + "print graph\n"
            + "insert Blind Lemon Jefferson<SEP>Long Lonesome Blues\n"
            + "insert Blind Lemon Jefferson<SEP>Long Lonesome Blues\n"
            + "insert Blind Lemon Jefferson<SEP>Long   Lonesome Blues\n"
            + "insert Blind Lemon Jefferson<SEP>long Lonesome Blues\n"
            + "insert Ma Rainey<SEP>Ma Rainey's Black Bottom\n"
            + "insert Ma Rainey<SEP>Long Lonesome Blues\n"
            + "insert Ma Rainey<SEP>Mississippi Boweavil Blues\n"
            + "insert Ma Rainey<SEP>Fixin' To Die Blues\n"
            + "print artist\n"
            + "print song\n"
            + "print graph\n"
            + "remove song Sleepy\n"
            + "remove artist ma rainey\n"
            + "remove artist Ma Rainey\n"
            + "print artist\n";
        // Exact expected output from the instructor's sample.
        String expected =
            "|When Summer's Through| does not exist in the Song data"
            + "base.\n"
            + "total songs: 0\n"
            + "total artists: 0\n"
            + "There are 0 connected components\n"
            + "The largest connected component has 0 elements\n"
            + "|Blind Lemon Jefferson| is added to the Artist database"
            + ".\n"
            + "|Long Lonesome Blues| is added to the Song database.\n"
            + "|Blind Lemon Jefferson<SEP>Long Lonesome Blues| duplica"
            + "tes a record already in the database.\n"
            + "|Long   Lonesome Blues| is added to the Song database.\n"
            + "|long Lonesome Blues| is added to the Song database.\n"
            + "|Ma Rainey| is added to the Artist database.\n"
            + "|Ma Rainey's Black Bottom| is added to the Song databas"
            + "e.\n"
            + "|Mississippi Boweavil Blues| is added to the Song datab"
            + "ase.\n"
            + "Song hash table size doubled.\n"
            + "|Fixin' To Die Blues| is added to the Song database.\n"
            + "0: |Blind Lemon Jefferson|\n"
            + "7: |Ma Rainey|\n"
            + "total artists: 2\n"
            + "1: |Fixin' To Die Blues|\n"
            + "2: |Mississippi Boweavil Blues|\n"
            + "7: |long Lonesome Blues|\n"
            + "15: |Long Lonesome Blues|\n"
            + "16: |Ma Rainey's Black Bottom|\n"
            + "19: |Long   Lonesome Blues|\n"
            + "total songs: 6\n"
            + "There are 1 connected components\n"
            + "The largest connected component has 8 elements\n"
            + "|Sleepy| does not exist in the Song database.\n"
            + "|ma rainey| does not exist in the Artist database.\n"
            + "|Ma Rainey| is removed from the Artist database.\n"
            + "0: |Blind Lemon Jefferson|\n"
            + "7: TOMBSTONE\n"
            + "total artists: 1\n";
        // The same command-reading loop used by the program's main method.
        BufferedReader reader = new BufferedReader(new StringReader(commands));
        GraphProject.processCommands(reader, 10);
        assertEquals(expected, systemOut().getHistory());
    }


    /**
     * Empty input produces no output.
     * @throws IOException if reading the command text fails
     */
    public void testEmptyInput() throws IOException
    {
        // An empty in-memory input stream requires no filesystem access.
        BufferedReader reader = new BufferedReader(new StringReader(""));
        GraphProject.processCommands(reader, 1);
        assertEquals("", systemOut().getHistory());
    }


    /**
     * The final command is processed even without a trailing newline.
     * @throws IOException if reading the command text fails
     */
    public void testFinalLineWithoutNewline() throws IOException
    {
        // A command ending immediately at the end of the in-memory input.
        BufferedReader reader = new BufferedReader(
            new StringReader("print graph"));
        GraphProject.processCommands(reader, 1);
        assertEquals("There are 0 connected components\n"
            + "The largest connected component has 0 elements\n",
            systemOut().getHistory());
    }


    /**
     * Reject missing and extra arguments.
     * @throws IOException if an unexpected file is opened
     */
    public void testArgumentCount() throws IOException
    {
        GraphProject.main(new String[0]);
        GraphProject.main(new String[] { "10" });
        GraphProject.main(new String[] { "10", "unused", "extra" });
        assertEquals("Usage: java GraphProject <initHashSize> <commandFile>\n"
            + "Usage: java GraphProject <initHashSize> <commandFile>\n"
            + "Usage: java GraphProject <initHashSize> <commandFile>\n",
            systemOut().getHistory());
    }


    /**
     * Running main on the instructor's sample input file produces the same
     * output as processing those commands directly.
     * @throws IOException if the sample file cannot be read
     */
    public void testMainReadsSampleFile() throws IOException
    {
        // Sample input location, locally or in the grading directory.
        Path input = Paths.get("SampleIO", "P4_sampleInput.txt");
        if (!Files.exists(input))
        {
            input = Paths.get("P4_sampleInput.txt");
        }
        assertTrue(Files.exists(input));
        // Output from processing the file's commands without main.
        GraphProject.processCommands(
            Files.newBufferedReader(input, StandardCharsets.UTF_8), 10);
        String expected = systemOut().getHistory();
        assertTrue(expected.contains("total artists: 1\n"));
        systemOut().clearHistory();
        GraphProject.main(new String[] { "10", input.toString() });
        assertEquals(expected, systemOut().getHistory());
    }


    /**
     * The smallest valid size passes validation and reaches the file open.
     */
    public void testMainSmallestSizeOpensFile()
    {
        try
        {
            GraphProject.main(new String[] { "1", "missing-command-file.txt" });
            fail("Expected the missing file to be reported");
        }
        catch (IOException exception)
        {
            assertEquals("", systemOut().getHistory());
        }
    }


    /**
     * Reject nonnumeric, zero, and negative sizes.
     * @throws IOException if an unexpected file is opened
     */
    public void testInvalidSizes() throws IOException
    {
        GraphProject.main(new String[] { "abc", "unused" });
        GraphProject.main(new String[] { "0", "unused" });
        GraphProject.main(new String[] { "-1", "unused" });
        assertEquals("Initial hash size must be a positive integer.\n"
            + "Initial hash size must be a positive integer.\n"
            + "Initial hash size must be a positive integer.\n",
            systemOut().getHistory());
    }
}
