import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        // Print a welcome banner
        System.out.println("============================================");
        System.out.println("   📊  DATA VISUALIZATION TOOL  📊");
        System.out.println("   Reads your CSV and creates charts!");
        System.out.println("============================================\n");

        Scanner scanner = new Scanner(System.in);

        // Step 1: Ask the user for the input file path
        System.out.print("Enter the path to your CSV file: ");
        String filePath = scanner.nextLine().trim();

        // Show the full absolute path so it's clear where Java is looking
        java.io.File fileCheck = new java.io.File(filePath);
        System.out.println("\n📂 Reading file: " + fileCheck.getAbsolutePath() + " ...");

        // Step 2: Read and parse the CSV file
        DataReader reader = new DataReader();
        boolean success = reader.loadFile(filePath);

        if (!success) {
            System.out.println("❌ Error: Could not read the file. Please check the file path and try again.");
            scanner.close();
            return;
        }

        System.out.println("✅ File loaded successfully!");
        System.out.println("   Rows found: " + reader.getRowCount());
        System.out.println("   Columns: " + reader.getHeaders());

        // Step 3: Analyze the data
        System.out.println("\n🔍 Analyzing data...");
        DataAnalyzer analyzer = new DataAnalyzer(reader);
        analyzer.analyze();
        System.out.println("✅ Analysis complete!");

        // Step 4: Print a quick summary in the console
        System.out.println("\n📋 QUICK SUMMARY:");
        System.out.println("------------------------------------------");
        analyzer.printSummary();

        // Step 5: Generate the HTML report with charts
        System.out.println("\n🎨 Generating visual report...");
        ReportGenerator generator = new ReportGenerator(reader, analyzer);
        String outputFile = "report.html";
        generator.generateReport(outputFile);
        System.out.println("✅ Report generated: " + outputFile);

        // Step 6: Automatically open report.html in the default browser
        System.out.println("\n🌐 Opening report in your browser...");
        try {
            java.io.File htmlFile = new java.io.File(outputFile);

            // Desktop.isDesktopSupported() checks if the OS supports browser launching
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop desktop = java.awt.Desktop.getDesktop();
                desktop.open(htmlFile); // Opens with the default browser
                System.out.println("✅ Browser opened!");
            } else {
                // Fallback for Linux systems where Desktop may not be supported
                new ProcessBuilder("xdg-open", htmlFile.getAbsolutePath()).start();
                System.out.println("✅ Browser opened!");
            }
        } catch (Exception e) {
            // If auto-open fails, just tell the user where the file is
            System.out.println("⚠️  Could not open browser automatically.");
            System.out.println("   Please open this file manually: "
                    + new java.io.File(outputFile).getAbsolutePath());
        }

        System.out.println("\n============================================");
        System.out.println("  🎉 Done! Check your browser for the charts!");
        System.out.println("============================================\n");

        scanner.close();
    }
}
