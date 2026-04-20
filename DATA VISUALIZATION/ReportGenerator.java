import java.io.*;
import java.util.*;

/**
 * ReportGenerator.java
 * ---------------------
 * This class generates a beautiful HTML report with interactive charts.
 *
 * It uses Chart.js (a free JavaScript library) to draw:
 *   1. Bar Chart  — compares numeric values across categories
 *   2. Line Chart — shows trends across rows
 *   3. Pie Chart  — shows proportion of category values
 *   4. Stats Cards — summary statistics (min, max, avg, sum)
 *
 * The output is a single self-contained HTML file you can open
 * in any web browser — no installation needed!
 */
public class ReportGenerator {

    private DataReader reader;
    private DataAnalyzer analyzer;

    // A list of nice colors for the charts
    private static final String[] CHART_COLORS = {
        "#6366f1", "#f59e0b", "#10b981", "#ef4444",
        "#3b82f6", "#8b5cf6", "#ec4899", "#14b8a6"
    };
    private static final String[] CHART_COLORS_ALPHA = {
        "rgba(99,102,241,0.15)", "rgba(245,158,11,0.15)",
        "rgba(16,185,129,0.15)", "rgba(239,68,68,0.15)",
        "rgba(59,130,246,0.15)", "rgba(139,92,246,0.15)",
        "rgba(236,72,153,0.15)", "rgba(20,184,166,0.15)"
    };

    public ReportGenerator(DataReader reader, DataAnalyzer analyzer) {
        this.reader = reader;
        this.analyzer = analyzer;
    }

    /**
     * Generates the complete HTML report and saves it to a file.
     *
     * @param outputPath  Path where the HTML file will be saved
     */
    public void generateReport(String outputPath) {
        StringBuilder html = new StringBuilder();

        html.append(buildHtmlHead());
        html.append(buildBody());
        html.append(buildHtmlTail());

        // Write to file
        try (PrintWriter pw = new PrintWriter(new FileWriter(outputPath))) {
            pw.print(html.toString());
        } catch (IOException e) {
            System.out.println("❌ Error writing report: " + e.getMessage());
        }
    }

    /** Builds the HTML <head> section with CSS styles */
    private String buildHtmlHead() {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <title>📊 Data Visualization Report</title>
              <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
              <link href="https://fonts.googleapis.com/css2?family=Sora:wght@300;400;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
              <style>
                *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

                :root {
                  --bg: #0a0b14;
                  --surface: #12141f;
                  --surface2: #1a1d2e;
                  --border: rgba(255,255,255,0.07);
                  --text: #e2e8f0;
                  --muted: #64748b;
                  --accent: #6366f1;
                  --accent2: #f59e0b;
                  --green: #10b981;
                  --red: #ef4444;
                }

                body {
                  font-family: 'Sora', sans-serif;
                  background: var(--bg);
                  color: var(--text);
                  min-height: 100vh;
                  padding: 2rem;
                  background-image:
                    radial-gradient(ellipse at 20% 0%, rgba(99,102,241,0.12) 0%, transparent 50%),
                    radial-gradient(ellipse at 80% 100%, rgba(245,158,11,0.08) 0%, transparent 50%);
                }

                .page-header {
                  text-align: center;
                  margin-bottom: 3rem;
                  padding: 3rem 2rem;
                  background: var(--surface);
                  border: 1px solid var(--border);
                  border-radius: 24px;
                  position: relative;
                  overflow: hidden;
                }
                .page-header::before {
                  content: '';
                  position: absolute;
                  inset: 0;
                  background: linear-gradient(135deg, rgba(99,102,241,0.08) 0%, transparent 60%);
                  pointer-events: none;
                }
                .page-header h1 {
                  font-size: 2.8rem;
                  font-weight: 700;
                  background: linear-gradient(135deg, #a5b4fc, #6366f1, #f59e0b);
                  -webkit-background-clip: text;
                  -webkit-text-fill-color: transparent;
                  background-clip: text;
                  margin-bottom: 0.5rem;
                }
                .page-header p {
                  color: var(--muted);
                  font-size: 1rem;
                  font-family: 'JetBrains Mono', monospace;
                }
                .badge {
                  display: inline-block;
                  background: rgba(99,102,241,0.15);
                  border: 1px solid rgba(99,102,241,0.3);
                  color: #a5b4fc;
                  font-family: 'JetBrains Mono', monospace;
                  font-size: 0.75rem;
                  padding: 0.25rem 0.75rem;
                  border-radius: 100px;
                  margin-bottom: 1.2rem;
                }

                /* Stats Cards */
                .stats-grid {
                  display: grid;
                  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
                  gap: 1rem;
                  margin-bottom: 2rem;
                }
                .stat-card {
                  background: var(--surface);
                  border: 1px solid var(--border);
                  border-radius: 16px;
                  padding: 1.4rem;
                  transition: transform 0.2s, border-color 0.2s;
                }
                .stat-card:hover {
                  transform: translateY(-3px);
                  border-color: rgba(99,102,241,0.4);
                }
                .stat-card .label {
                  font-size: 0.72rem;
                  color: var(--muted);
                  text-transform: uppercase;
                  letter-spacing: 0.08em;
                  margin-bottom: 0.4rem;
                  font-family: 'JetBrains Mono', monospace;
                }
                .stat-card .value {
                  font-size: 1.6rem;
                  font-weight: 700;
                  color: var(--text);
                }
                .stat-card .sub {
                  font-size: 0.75rem;
                  color: var(--muted);
                  margin-top: 0.2rem;
                }
                .stat-card .dot {
                  width: 8px; height: 8px;
                  border-radius: 50%;
                  display: inline-block;
                  margin-right: 4px;
                }

                /* Section */
                .section-title {
                  font-size: 1.1rem;
                  font-weight: 600;
                  color: var(--muted);
                  text-transform: uppercase;
                  letter-spacing: 0.1em;
                  margin: 2.5rem 0 1rem;
                  display: flex;
                  align-items: center;
                  gap: 0.5rem;
                }
                .section-title::after {
                  content: '';
                  flex: 1;
                  height: 1px;
                  background: var(--border);
                }

                /* Charts Grid */
                .chart-grid {
                  display: grid;
                  grid-template-columns: repeat(auto-fit, minmax(480px, 1fr));
                  gap: 1.5rem;
                  margin-bottom: 2rem;
                }
                .chart-card {
                  background: var(--surface);
                  border: 1px solid var(--border);
                  border-radius: 20px;
                  padding: 1.8rem;
                  transition: border-color 0.2s;
                }
                .chart-card:hover { border-color: rgba(99,102,241,0.3); }
                .chart-card h3 {
                  font-size: 1rem;
                  font-weight: 600;
                  margin-bottom: 0.3rem;
                }
                .chart-card .chart-desc {
                  font-size: 0.8rem;
                  color: var(--muted);
                  margin-bottom: 1.4rem;
                }
                .chart-wrapper { position: relative; height: 300px; }

                /* Data Table */
                .table-card {
                  background: var(--surface);
                  border: 1px solid var(--border);
                  border-radius: 20px;
                  overflow: hidden;
                  margin-bottom: 2rem;
                }
                table { width: 100%; border-collapse: collapse; }
                thead { background: var(--surface2); }
                th {
                  padding: 1rem 1.2rem;
                  text-align: left;
                  font-size: 0.75rem;
                  font-weight: 600;
                  color: var(--muted);
                  text-transform: uppercase;
                  letter-spacing: 0.08em;
                  font-family: 'JetBrains Mono', monospace;
                  border-bottom: 1px solid var(--border);
                }
                td {
                  padding: 0.85rem 1.2rem;
                  font-size: 0.9rem;
                  border-bottom: 1px solid var(--border);
                  font-family: 'JetBrains Mono', monospace;
                }
                tr:last-child td { border-bottom: none; }
                tr:hover td { background: rgba(255,255,255,0.02); }

                .footer {
                  text-align: center;
                  margin-top: 3rem;
                  padding-top: 2rem;
                  border-top: 1px solid var(--border);
                  color: var(--muted);
                  font-size: 0.8rem;
                  font-family: 'JetBrains Mono', monospace;
                }

                @media (max-width: 600px) {
                  .chart-grid { grid-template-columns: 1fr; }
                  .page-header h1 { font-size: 1.8rem; }
                  body { padding: 1rem; }
                }
              </style>
            </head>
            <body>
            """;
    }

    /** Builds the main HTML body content */
    private String buildBody() {
        StringBuilder sb = new StringBuilder();

        // ── Header ──────────────────────────────────────────
        sb.append("""
            <div class="page-header">
              <div class="badge">📊 DATA VISUALIZATION REPORT</div>
              <h1>Your Data, Visualized</h1>
              <p>Generated by Java Data Visualization Tool &nbsp;·&nbsp; """)
          .append(reader.getRowCount()).append(" rows &nbsp;·&nbsp; ")
          .append(reader.getColumnCount()).append(" columns</p>")
          .append("</div>\n");

        // ── Stats Cards ──────────────────────────────────────
        Map<String, DataAnalyzer.StatResult> stats = analyzer.getColumnStats();
        if (!stats.isEmpty()) {
            sb.append("<div class=\"section-title\">📈 Key Statistics</div>\n");
            sb.append("<div class=\"stats-grid\">\n");
            int colorIdx = 0;
            for (Map.Entry<String, DataAnalyzer.StatResult> e : stats.entrySet()) {
                String color = CHART_COLORS[colorIdx % CHART_COLORS.length];
                DataAnalyzer.StatResult s = e.getValue();
                sb.append(String.format("""
                    <div class="stat-card">
                      <div class="label"><span class="dot" style="background:%s"></span>%s</div>
                      <div class="value">%.2f</div>
                      <div class="sub">avg &nbsp;·&nbsp; max: %.2f &nbsp;·&nbsp; min: %.2f</div>
                    </div>
                    """, color, e.getKey(), s.average, s.max, s.min));
                colorIdx++;
            }
            sb.append("</div>\n");
        }

        // ── Charts ───────────────────────────────────────────
        sb.append("<div class=\"section-title\">📊 Charts</div>\n");
        sb.append("<div class=\"chart-grid\">\n");
        sb.append(buildBarChart());
        sb.append(buildLineChart());
        if (!analyzer.getCategoryFrequency().isEmpty()) {
            sb.append(buildPieChart());
        }
        sb.append(buildRadarChart());
        sb.append("</div>\n");

        // ── Data Table ───────────────────────────────────────
        sb.append("<div class=\"section-title\">🗃️ Raw Data</div>\n");
        sb.append(buildDataTable());

        // ── Footer ───────────────────────────────────────────
        sb.append("""
            <div class="footer">
              Generated with ❤️ using Java Data Visualization Tool &nbsp;·&nbsp;
              Charts powered by Chart.js
            </div>
            """);

        return sb.toString();
    }

    /** Bar Chart — one bar per row, one dataset per numeric column */
    private String buildBarChart() {
        List<String> labels = analyzer.getLabels();
        Map<String, DataAnalyzer.StatResult> stats = analyzer.getColumnStats();

        StringBuilder datasets = new StringBuilder();
        int colorIdx = 0;
        for (String colName : stats.keySet()) {
            List<Double> values = reader.getNumericColumn(reader.getHeaderList().indexOf(colName));
            String color = CHART_COLORS[colorIdx % CHART_COLORS.length];
            String alpha = CHART_COLORS_ALPHA[colorIdx % CHART_COLORS_ALPHA.length];

            if (colorIdx > 0) datasets.append(",\n");
            datasets.append(String.format("""
                {
                  label: '%s',
                  data: %s,
                  backgroundColor: '%s',
                  borderColor: '%s',
                  borderWidth: 2,
                  borderRadius: 6,
                  borderSkipped: false
                }""", colName, toJsArray(values), alpha, color));
            colorIdx++;
        }

        return String.format("""
            <div class="chart-card">
              <h3>Bar Chart</h3>
              <p class="chart-desc">Comparing values across categories</p>
              <div class="chart-wrapper">
                <canvas id="barChart"></canvas>
              </div>
            </div>
            <script>
              new Chart(document.getElementById('barChart'), {
                type: 'bar',
                data: {
                  labels: %s,
                  datasets: [%s]
                },
                options: {
                  responsive: true, maintainAspectRatio: false,
                  plugins: { legend: { labels: { color: '#94a3b8', font: { family: 'Sora' } } } },
                  scales: {
                    x: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.04)' } },
                    y: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.04)' } }
                  }
                }
              });
            </script>
            """, toJsStringArray(labels), datasets.toString());
    }

    /** Line Chart — shows trends */
    private String buildLineChart() {
        List<String> labels = analyzer.getLabels();
        Map<String, DataAnalyzer.StatResult> stats = analyzer.getColumnStats();

        StringBuilder datasets = new StringBuilder();
        int colorIdx = 0;
        for (String colName : stats.keySet()) {
            int colIdx = reader.getHeaderList().indexOf(colName);
            List<Double> values = reader.getNumericColumn(colIdx);
            String color = CHART_COLORS[colorIdx % CHART_COLORS.length];

            if (colorIdx > 0) datasets.append(",\n");
            datasets.append(String.format("""
                {
                  label: '%s',
                  data: %s,
                  borderColor: '%s',
                  backgroundColor: 'transparent',
                  tension: 0.4,
                  pointBackgroundColor: '%s',
                  pointRadius: 4,
                  pointHoverRadius: 6,
                  borderWidth: 2.5
                }""", colName, toJsArray(values), color, color));
            colorIdx++;
        }

        return String.format("""
            <div class="chart-card">
              <h3>Line Chart</h3>
              <p class="chart-desc">Trends across the dataset</p>
              <div class="chart-wrapper">
                <canvas id="lineChart"></canvas>
              </div>
            </div>
            <script>
              new Chart(document.getElementById('lineChart'), {
                type: 'line',
                data: {
                  labels: %s,
                  datasets: [%s]
                },
                options: {
                  responsive: true, maintainAspectRatio: false,
                  plugins: { legend: { labels: { color: '#94a3b8', font: { family: 'Sora' } } } },
                  scales: {
                    x: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.04)' } },
                    y: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.04)' } }
                  }
                }
              });
            </script>
            """, toJsStringArray(labels), datasets.toString());
    }

    /** Pie Chart — distribution of first category column */
    private String buildPieChart() {
        Map<String, Map<String, Integer>> catFreq = analyzer.getCategoryFrequency();
        if (catFreq.isEmpty()) return "";

        // Use the first category column
        Map.Entry<String, Map<String, Integer>> firstCat = catFreq.entrySet().iterator().next();
        String colName = firstCat.getKey();
        Map<String, Integer> freq = firstCat.getValue();

        List<String> pieLabelsList = new ArrayList<>(freq.keySet());
        List<Integer> pieData = new ArrayList<>(freq.values());

        // Build color list
        StringBuilder colors = new StringBuilder("[");
        for (int i = 0; i < pieLabelsList.size(); i++) {
            if (i > 0) colors.append(",");
            colors.append("'").append(CHART_COLORS[i % CHART_COLORS.length]).append("'");
        }
        colors.append("]");

        return String.format("""
            <div class="chart-card">
              <h3>Pie Chart — %s</h3>
              <p class="chart-desc">Distribution of category values</p>
              <div class="chart-wrapper">
                <canvas id="pieChart"></canvas>
              </div>
            </div>
            <script>
              new Chart(document.getElementById('pieChart'), {
                type: 'doughnut',
                data: {
                  labels: %s,
                  datasets: [{
                    data: %s,
                    backgroundColor: %s,
                    borderWidth: 0,
                    hoverOffset: 10
                  }]
                },
                options: {
                  responsive: true, maintainAspectRatio: false,
                  cutout: '62%%',
                  plugins: {
                    legend: {
                      position: 'right',
                      labels: { color: '#94a3b8', padding: 12, font: { family: 'Sora' } }
                    }
                  }
                }
              });
            </script>
            """, colName, toJsStringArray(pieLabelsList), toJsIntArray(pieData), colors.toString());
    }

    /** Radar Chart — normalized comparison of all numeric columns */
    private String buildRadarChart() {
        Map<String, DataAnalyzer.StatResult> stats = analyzer.getColumnStats();
        if (stats.size() < 2) return "";

        // Use the average values of each column for each "row group"
        // Simplified: just show per-column averages as a single radar
        List<String> colNames = new ArrayList<>(stats.keySet());
        List<Double> avgValues = new ArrayList<>();
        for (String col : colNames) {
            avgValues.add(stats.get(col).average);
        }

        return String.format("""
            <div class="chart-card">
              <h3>Radar Chart</h3>
              <p class="chart-desc">Average values across all numeric columns</p>
              <div class="chart-wrapper">
                <canvas id="radarChart"></canvas>
              </div>
            </div>
            <script>
              new Chart(document.getElementById('radarChart'), {
                type: 'radar',
                data: {
                  labels: %s,
                  datasets: [{
                    label: 'Average Values',
                    data: %s,
                    borderColor: '#6366f1',
                    backgroundColor: 'rgba(99,102,241,0.12)',
                    pointBackgroundColor: '#6366f1',
                    borderWidth: 2,
                    pointRadius: 4
                  }]
                },
                options: {
                  responsive: true, maintainAspectRatio: false,
                  plugins: { legend: { labels: { color: '#94a3b8', font: { family: 'Sora' } } } },
                  scales: {
                    r: {
                      ticks: { color: '#64748b', backdropColor: 'transparent' },
                      grid: { color: 'rgba(255,255,255,0.06)' },
                      angleLines: { color: 'rgba(255,255,255,0.06)' },
                      pointLabels: { color: '#94a3b8', font: { family: 'Sora', size: 12 } }
                    }
                  }
                }
              });
            </script>
            """, toJsStringArray(colNames), toJsArray(avgValues));
    }

    /** HTML table showing all the raw data */
    private String buildDataTable() {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"table-card\">\n<table>\n<thead><tr>\n");

        for (String h : reader.getHeaderList()) {
            sb.append("<th>").append(escapeHtml(h)).append("</th>\n");
        }
        sb.append("</tr></thead>\n<tbody>\n");

        for (List<String> row : reader.getRows()) {
            sb.append("<tr>\n");
            for (String cell : row) {
                sb.append("<td>").append(escapeHtml(cell)).append("</td>\n");
            }
            sb.append("</tr>\n");
        }

        sb.append("</tbody></table></div>\n");
        return sb.toString();
    }

    /** Closing HTML tags */
    private String buildHtmlTail() {
        return "</body>\n</html>\n";
    }

    // ── Utility Helpers ─────────────────────────────────────

    /** Converts a list of doubles to a JavaScript array string like [1.0, 2.5, 3.0] */
    private String toJsArray(List<Double> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(String.format("%.2f", values.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    /** Converts a list of integers to a JS array like [5, 10, 3] */
    private String toJsIntArray(List<Integer> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(values.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    /** Converts a list of strings to a JS array like ['Jan', 'Feb', 'Mar'] */
    private String toJsStringArray(List<String> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append("'").append(values.get(i).replace("'", "\\'")).append("'");
        }
        sb.append("]");
        return sb.toString();
    }

    /** Escapes HTML special characters to avoid broken HTML */
    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }
}
