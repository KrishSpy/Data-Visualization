import java.io.*;
import java.util.*;

/**
 * DataReader.java
 * ---------------
 * This class is responsible for reading and parsing a CSV file.
 *
 * A CSV (Comma-Separated Values) file looks like this:
 *   Month,Sales,Expenses,Profit
 *   January,5000,3000,2000
 *   February,6000,3200,2800
 *
 * This class stores:
 *   - headers  → the column names (first row)
 *   - rows     → all the data rows (list of string arrays)
 */
public class DataReader {

    // List of column names (from the first row of the CSV)
    private List<String> headers = new ArrayList<>();

    // All data rows - each row is a list of string values
    private List<List<String>> rows = new ArrayList<>();

    /**
     * Loads and parses a CSV file.
     *
     * @param filePath  Path to the CSV file
     * @return true if successful, false if there was an error
     */
    public boolean loadFile(String filePath) {
        // Show the current working directory so the user knows where to put the file
        String workingDir = System.getProperty("user.dir");
        System.out.println("   (Looking in: " + workingDir + ")");

        // try-with-resources automatically closes the reader even if an error occurs
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                // Skip empty lines
                if (line.trim().isEmpty()) continue;

                // Split the line by comma to get individual values
                String[] values = line.split(",");

                if (isFirstLine) {
                    // First line contains the headers (column names)
                    for (String val : values) {
                        headers.add(val.trim());
                    }
                    isFirstLine = false;
                } else {
                    // All other lines are data rows
                    List<String> row = new ArrayList<>();
                    for (String val : values) {
                        row.add(val.trim());
                    }
                    rows.add(row);
                }
            }

            return !headers.isEmpty(); // Return true if we got at least headers

        } catch (FileNotFoundException e) {
            System.out.println("❌ File not found: " + filePath);
            System.out.println("   Make sure '" + filePath + "' exists in: " + workingDir);
            return false;
        } catch (IOException e) {
            System.out.println("❌ Error reading file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns column names as a comma-separated string.
     */
    public String getHeaders() {
        return String.join(", ", headers);
    }

    /**
     * Returns the list of header names.
     */
    public List<String> getHeaderList() {
        return headers;
    }

    /**
     * Returns all data rows.
     */
    public List<List<String>> getRows() {
        return rows;
    }

    /**
     * Returns the number of data rows (not counting headers).
     */
    public int getRowCount() {
        return rows.size();
    }

    /**
     * Returns the number of columns.
     */
    public int getColumnCount() {
        return headers.size();
    }

    /**
     * Gets a specific column's values as a list of strings.
     *
     * @param columnIndex  Index of the column (0 = first column)
     */
    public List<String> getColumn(int columnIndex) {
        List<String> column = new ArrayList<>();
        for (List<String> row : rows) {
            if (columnIndex < row.size()) {
                column.add(row.get(columnIndex));
            }
        }
        return column;
    }

    /**
     * Gets a column by its name.
     *
     * @param columnName  Name of the column
     * @return list of values, or empty list if column not found
     */
    public List<String> getColumnByName(String columnName) {
        int index = headers.indexOf(columnName);
        if (index == -1) return new ArrayList<>();
        return getColumn(index);
    }

    /**
     * Tries to check if a column contains numeric values.
     *
     * @param columnIndex  Index of the column
     * @return true if the column has numeric data
     */
    public boolean isNumericColumn(int columnIndex) {
        List<String> col = getColumn(columnIndex);
        if (col.isEmpty()) return false;

        int numericCount = 0;
        for (String val : col) {
            try {
                Double.parseDouble(val);
                numericCount++;
            } catch (NumberFormatException e) {
                // Not a number
            }
        }
        // Consider numeric if more than 50% of values are numbers
        return numericCount > col.size() / 2;
    }

    /**
     * Gets numeric values from a column (skips non-numeric values).
     *
     * @param columnIndex  Index of the column
     * @return list of double values
     */
    public List<Double> getNumericColumn(int columnIndex) {
        List<Double> result = new ArrayList<>();
        for (String val : getColumn(columnIndex)) {
            try {
                result.add(Double.parseDouble(val));
            } catch (NumberFormatException e) {
                // Skip non-numeric values
            }
        }
        return result;
    }
}
