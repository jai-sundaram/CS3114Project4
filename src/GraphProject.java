import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/*
 * On my honor:
 *
 * - I have not used source code obtained from another
 *   current or former student, or any other unauthorized
 *   source, either modified or unmodified.
 *
 * - All source code and documentation used in my program
 *   is either my original work, was derived by me from
 *   the source code published in the textbook for this
 *   course, or was developed with assistance disclosed
 *   below in accordance with course policies.
 *
 * - I have not discussed coding details about this
 *   project with anyone other than my partner (in the
 *   case of a joint submission), instructor, ACM/UPE
 *   tutors, or the TAs assigned to this course.
 *   I understand that I may discuss the concepts of
 *   this program with other students, and that another
 *   student may help me debug my program so long as
 *   neither of us writes anything during the discussion
 *   or modifies any computer file during the discussion.
 *   I have violated neither the spirit nor letter of
 *   this restriction.
 *
 * - Regarding the use of generative AI tools or other
 *   assistance, I declare ONE of the following:
 *
 *   OPTION 2: Assistance Disclosure
 *
 *   During the preparation of this assignment,
 *   Yaswanth Uppalapati and Jai Sundaram used Claude Code and Codex in the
 *   project for assistance in implementation, debugging, and assistance
 *   with concepts + structure.
 *
 *   After using this tool, we reviewed and edited
 *   the content as needed to ensure its accuracy and
 *   take full responsibility for the submitted work
 *   in relation to grading.
 *
 *   I understand that I am responsible for being able
 *   to complete and explain this work without the use
 *   of assistance.
 *
 * - I understand that disclosing the use of a tool
 *   does not automatically make its use authorized.
 *   All assistance must comply with the course's
 *   academic integrity policies.
 */

/**
 * Read a command file and manage a database of artists and songs.
 * Usage: {@code java GraphProject <init-hash-size> <command-file>}
 *
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class GraphProject
{
    /** Required number of command-line arguments. */
    private static final int ARGUMENT_COUNT = 2;

    /** Create an application entry point. */
    public GraphProject()
    {
        // The database is created when main processes the command line.
    }


    /**
     * Process the command file using the requested initial hash size.
     * @param args
     *     Command line parameters
     * @throws IOException if the command file cannot be read
     */
    public static void main(String[] args) throws IOException
    {
        if (args.length != ARGUMENT_COUNT)
        {
            System.out.println("Usage: java GraphProject <initHashSize> "
                + "<commandFile>");
            return;
        }
        // Initial capacity parsed from the first command-line argument.
        int capacity;
        try
        {
            capacity = Integer.parseInt(args[0]);
        }
        catch (NumberFormatException exception)
        {
            // Invalid numeric input is reported without opening the file.
            System.out.println("Initial hash size must be a positive integer.");
            return;
        }
        if (capacity < 1)
        {
            System.out.println("Initial hash size must be a positive integer.");
            return;
        }
        // Reader closes even if processing or reading fails.
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(args[1]),
            StandardCharsets.UTF_8))
        {
            processCommands(reader, capacity);
        }
    }


    /**
     * Read commands from either a file reader or an in-memory test reader.
     * @param reader source of command lines
     * @param capacity initial size of both hash tables
     * @throws IOException if reading a command fails
     */
    static void processCommands(BufferedReader reader, int capacity)
        throws IOException
    {
        // Database shared by all commands in this invocation.
        SongsDB database = new SongsDB(capacity);
        // Current command; null marks the end of the input.
        String command;
        while ((command = reader.readLine()) != null)
        {
            database.process(command);
        }
    }
}
