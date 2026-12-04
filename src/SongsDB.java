/**
 * Coordinates the artist table, song table, and recording graph.
 *
 * @author Yaswanth Uppalapati
 * @author Jai Sundaram
 * @version 2026.12.03
 */
public class SongsDB
{
    /** Literal separator in an insert command. */
    private static final String SEPARATOR = "<SEP>";
    /** Artist names and graph nodes. */
    private final Hash artists;
    /** Song titles and graph nodes. */
    private final Hash songs;
    /** Undirected recording relationships. */
    private final Graph graph;

    /**
     * Create an empty database.
     * @param capacity initial size for both hash tables
     */
    public SongsDB(int capacity)
    {
        artists = new Hash(capacity);
        songs = new Hash(capacity);
        graph = new Graph(capacity);
    }


    /**
     * Process one command, preserving whitespace inside names.
     * @param command complete input line
     */
    public void process(String command)
    {
        // First space separates the verb from its argument.
        int space = command.indexOf(' ');
        if (space < 0)
        {
            System.out.println("Unrecognized command: " + command);
            return;
        }
        // Command verb and unmodified argument.
        String verb = command.substring(0, space);
        String argument = command.substring(space + 1);
        if (verb.equals("insert"))
        {
            // Position separating the artist name and song title.
            int separator = argument.indexOf(SEPARATOR);
            if (separator < 0)
            {
                System.out.println("Invalid insert command: " + command);
                return;
            }
            insert(argument.substring(0, separator),
                argument.substring(separator + SEPARATOR.length()));
        }
        else if (verb.equals("remove"))
        {
            // Space between the record type and exact name.
            int typeEnd = argument.indexOf(' ');
            if (typeEnd < 0)
            {
                System.out.println("Invalid remove command: " + command);
                return;
            }
            remove(argument.substring(0, typeEnd),
                argument.substring(typeEnd + 1));
        }
        else if (verb.equals("print"))
        {
            print(argument);
        }
        else
        {
            System.out.println("Unrecognized command: " + command);
        }
    }


    /**
     * Insert missing names and their recording relationship.
     * @param artist artist name
     * @param song song title
     */
    public void insert(String artist, String song)
    {
        // Existing node numbers, or -1 for new names.
        int artistNode = artists.getNode(artist);
        int songNode = songs.getNode(song);
        if (graph.hasEdge(artistNode, songNode))
        {
            System.out.println("|" + artist + SEPARATOR + song
                + "| duplicates a record already in the database.");
            return;
        }
        if (artistNode < 0)
        {
            artistNode = addName(artists, artist, "Artist");
        }
        if (songNode < 0)
        {
            songNode = addName(songs, song, "Song");
        }
        graph.addEdge(artistNode, songNode);
    }


    /**
     * Remove one name and all its recording relationships.
     * @param type artist or song
     * @param name exact name to remove
     */
    public void remove(String type, String name)
    {
        // Table selected by the command type.
        Hash table = selectTable(type);
        if (table == null)
        {
            System.out.println("Unknown database: " + type);
            return;
        }
        // Display label and removed vertex number.
        String label = type.equals("artist") ? "Artist" : "Song";
        int node = table.remove(name);
        if (node < 0)
        {
            System.out.println("|" + name + "| does not exist in the "
                + label + " database.");
        }
        else
        {
            graph.removeNode(node);
            System.out.println("|" + name + "| is removed from the "
                + label + " database.");
        }
    }


    /**
     * Print one hash table or current graph statistics.
     * @param type artist, song, or graph
     */
    public void print(String type)
    {
        if (type.equals("graph"))
        {
            // Component count and largest component size.
            int[] statistics = graph.statistics();
            System.out.println("There are " + statistics[Graph.COMPONENT_COUNT]
                + " connected components");
            System.out.println("The largest connected component has "
                + statistics[Graph.LARGEST_SIZE] + " elements");
            return;
        }
        // Table selected by the command type.
        Hash table = selectTable(type);
        if (table == null)
        {
            System.out.println("Unknown database: " + type);
            return;
        }
        table.print();
        System.out.println("total " + type + "s: " + table.size());
    }


    /**
     * Create a vertex and announce its insertion into a table.
     * @param table destination table
     * @param name new name
     * @param label capitalized database label
     * @return new graph node number
     */
    private int addName(Hash table, String name, String label)
    {
        // Vertex for the new artist or song.
        int node = graph.addNode();
        if (table.insert(name, node))
        {
            System.out.println(label + " hash table size doubled.");
        }
        System.out.println("|" + name + "| is added to the " + label
            + " database.");
        return node;
    }


    /**
     * Select a table without conflating artist and song names.
     * @param type lower-case record type
     * @return matching table, or null for an unknown type
     */
    private Hash selectTable(String type)
    {
        if (type.equals("artist"))
        {
            return artists;
        }
        if (type.equals("song"))
        {
            return songs;
        }
        return null;
    }
}
