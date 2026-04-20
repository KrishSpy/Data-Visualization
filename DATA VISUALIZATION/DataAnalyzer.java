import java.util.*;

/**
 * DataAnalyzer.java
 * ------------------
 * This class analyzes the data loaded by DataReader.
 * It computes statistics like:
 *   - Total (sum) of numeric columns
 *   - Average (mean)
 *   - Minimum and Maximum values
 *   - Value frequency counts (for text columns)
 */
public class DataAnalyzer {

    private DataReader reader;

    // Stores stats for each numeric column
    // Key = column name, Value = StatResult object
    private Map<String, StatResult> columnStats = new LinkedHashMap<>();

    // Stores frequency counts for text/category columns
    // Key = column name, Value = Map<value, count>
    private Map<String, Map<String, Integer>> categoryFrequency = new LinkedHashMap<>();

    /**
     * Constructor — takes a DataReader that already has data loaded.
     */
    public DataAnalyzer(DataReader reader) {
        this.reader = reader;
    }

    /**
     * Analyzes all columns in the dataset.
     * - Numeric columns → compute statistics
     * - Text columns → compute frequency counts
     */
    public void analyze() {
        List<String> headers = reader.getHeaderList();

        for (int i = 0; i < reader.getColumnCount(); i++) {
            String colName = headers.get(i);

            if (reader.isNumericColumn(i)) {
                // Compute stats for numeric columns
                List<Double> values = reader.getNumericColumn(i);
                StatResult stat = computeStats(values);
                columnStats.put(colName, stat);
            } else {
                // Compute frequency for text/category columns
                List<String> values = reader.getColumn(i);
                Map<String, Integer> freq = computeFrequency(values);
                categoryFrequency.put(colName, freq);
            }
        }
    }

    /**
     * Computes statistics for a list of numbers.
     */
    private StatResult computeStats(List<Double> values) {
        if (values.isEmpty()) return new StatResult(0, 0, 0, 0, 0);

        double sum = 0;
        double min = values.get(0);
        double max = values.get(0);

        for (double v : values) {
            sum += v;
            if (v < min) min = v;
            if (v > max) max = v;
        }

        double average = sum / values.size();
        return new StatResult(sum, average, min, max, values.size());
    }

    /**
     * Counts how many times each value appears in the list.
     */
    private Map<String, Integer> computeFrequency(List<String> values) {
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (String val : values) {
            freq.put(val, freq.getOrDefault(val, 0) + 1);
        }
        return freq;
    }

    /**
     * Prints a simple summary to the console.
     */
    public void printSummary() {
        // Print numeric column stats
        if (!columnStats.isEmpty()) {
            System.out.println("Numeric Columns:");
            for (Map.Entry<String, StatResult> entry : columnStats.entrySet()) {
                StatResult s = entry.getValue();
                System.out.printf("  %-15s → Sum: %-10.2f  Avg: %-10.2f  Min: %-8.2f  Max: %.2f%n",
                        entry.getKey(), s.sum, s.average, s.min, s.max);
            }
        }

        // Print category column info
        if (!categoryFrequency.isEmpty()) {
            System.out.println("\nCategory Columns:");
            for (Map.Entry<String, Map<String, Integer>> entry : categoryFrequency.entrySet()) {
                System.out.println("  " + entry.getKey() + " → " + entry.getValue().size() + " unique values");
            }
        }
    }

    /**
     * Gets the labels from the first text column (used for chart X-axis).
     */
    public List<String> getLabels() {
        // Try to get the first non-numeric column as labels
        for (int i = 0; i < reader.getColumnCount(); i++) {
            if (!reader.isNumericColumn(i)) {
                return reader.getColumn(i);
            }
        }
        // If all columns are numeric, use row numbers as labels
        List<String> numbered = new ArrayList<>();
        for (int i = 1; i <= reader.getRowCount(); i++) {
            numbered.add("Row " + i);
        }
        return numbered;
    }

    /**
     * Gets the stats map for all numeric columns.
     */
    public Map<String, StatResult> getColumnStats() {
        return columnStats;
    }

    /**
     * Gets the frequency map for category columns.
     */
    public Map<String, Map<String, Integer>> getCategoryFrequency() {
        return categoryFrequency;
    }

    /**
     * Gets the DataReader (needed by ReportGenerator).
     */
    public DataReader getReader() {
        return reader;
    }

    // -------------------------------------------------------
    //  Inner class to hold statistics for one numeric column
    // -------------------------------------------------------
    public static class StatResult {
        public double sum;
        public double average;
        public double min;
        public double max;
        public int count;

        public StatResult(double sum, double average, double min, double max, int count) {
            this.sum = sum;
            this.average = average;
            this.min = min;
            this.max = max;
            this.count = count;
        }
    }
}
