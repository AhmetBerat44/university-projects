import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/** Entry point. The two command-line arguments are the input and output paths. */
public class Main {

    /**
     * Reads commands from the input file, forwards each one to Main_System,
     * and writes the returned output to the output file.
     */
    public static void main(String[] args) {
        // Both  input path and an output path are required
        if (args.length != 2) {
            java.lang.System.err.println("Usage: java Main <input file> <output file>");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(args[0]));
             BufferedWriter writer = new BufferedWriter(new FileWriter(args[1]))) {

            // Holds all state,class,and methods: houses, AVL tree, search sessions and active count
            Main_System system = new Main_System();

            String line;
            while ((line = reader.readLine()) != null) {
                // Skip blank lines
                if (!line.trim().isEmpty()) {
                    // Split into pieces; p[0] is the command name
                    String[] p = line.trim().split("\\s+");
                    String result;

                    // Add <ID> <Price> <Size>
                    if (p[0].equals("Add")) {
                        result = system.add(p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]));
                        writer.write(result + "\n");
                    }
                    // Remove <ID>
                    if (p[0].equals("Remove")) {
                        result = system.remove(p[1]);
                        writer.write(result + "\n");
                    }
                    // Update <ID> <NewPrice>
                    if (p[0].equals("Update")) {
                        result = system.Update(p[1], Integer.parseInt(p[2]));
                        writer.write(result + "\n");
                    }
                    // Count
                    if (p[0].equals("Count")) {
                        result = system.Count();
                        writer.write(result + "\n");
                    }
                    // Search <SearchID> <MaxPrice> <MinSize> <Count>
                    if (p[0].equals("Search")) {
                        result = system.search(p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]));
                        writer.write(result + "\n");
                    }
                    // Buy <SearchID> <Index>
                    if (p[0].equals("Buy")) {
                        result = system.buy(p[1], Integer.parseInt(p[2]));
                        writer.write(result + "\n");
                    }
                    // Close <SearchID>
                    if (p[0].equals("Close")) {
                        result = system.close(p[1]);
                        writer.write(result + "\n");
                    }
                    // TotalPrice <MaxPrice> <MinSize>
                    if (p[0].equals("TotalPrice")) {
                        result = system.getTotalPrice(Integer.parseInt(p[1]), Integer.parseInt(p[2]));
                        writer.write(result + "\n");
                    }
                }
            }
        } catch (IOException exception) {
            java.lang.System.err.println("File operation failed: " + exception.getMessage());
        }
    }
}