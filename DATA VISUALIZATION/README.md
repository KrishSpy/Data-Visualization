# 📊 Java Data Visualization Tool
### A Beginner-Friendly Java Project

---

## 🎯 What Does This Project Do?

This Java project reads a **CSV file** you provide, analyzes the data, and generates a beautiful **interactive HTML report** with:

- 📊 **Bar Chart** — compare values across categories
- 📈 **Line Chart** — see trends over time
- 🍩 **Pie/Donut Chart** — see proportions of category values
- 🕸️ **Radar Chart** — compare averages across numeric columns
- 🗃️ **Data Table** — view your raw data neatly
- 📋 **Stats Cards** — min, max, average, sum at a glance

---

## 🗂️ Project Structure

```
DataVisualization/
├── src/
│   ├── Main.java            ← Entry point — run this!
│   ├── DataReader.java      ← Reads and parses the CSV file
│   ├── DataAnalyzer.java    ← Computes statistics from the data
│   └── ReportGenerator.java ← Builds the HTML report with charts
│
├── sample_data.csv          ← Example input file (monthly business data)
├── README.md                ← You are here!
└── out/                     ← (created after compiling)
```

---

## ✅ Requirements

- **Java 17 or higher** (uses text blocks — `"""..."""`)
- A terminal / command prompt
- Any web browser (Chrome, Firefox, Edge, Safari)

---

## 🚀 How To Run

### Step 1: Compile all Java files
Open your terminal inside the `DataVisualization/` folder and run:

```bash
mkdir -p out
javac src/*.java -d out/
```

### Step 2: Run the program
```bash
java -cp out/ Main
```

### Step 3: Follow the prompts
```
Enter the path to your CSV file (or press Enter for 'sample_data.csv'):
```
- Press **Enter** to use the included sample file
- Or type a path like `C:/Users/You/data.csv` (Windows) or `~/data.csv` (Mac/Linux)

### Step 4: Open the report
After running, a file called **`report.html`** is created.  
Open it in your browser — you'll see the full interactive dashboard!

---

## 📄 CSV File Format

Your CSV file must:
1. Have **column names in the first row** (headers)
2. Use **commas** to separate values
3. Have at least **one text column** (for labels) and **one numeric column** (for chart values)

### ✅ Example Format:
```
Month,Sales,Expenses,Profit
January,52000,31000,21000
February,48000,29500,18500
March,61000,34000,27000
```

### 💡 Tips:
- Column names can be anything (Month, Name, City, Score...)
- Numeric values should be plain numbers (no `$`, `%`, commas inside numbers)
- Text columns are automatically used as chart labels
- Multiple numeric columns will each get their own color on the charts

---

## 🧠 How It Works (For Beginners)

| Class | Responsibility |
|-------|---------------|
| `Main.java` | Asks user for file path, calls all other classes in order |
| `DataReader.java` | Opens the CSV file, reads it line by line, splits by commas |
| `DataAnalyzer.java` | Loops through columns, computes sum/avg/min/max |
| `ReportGenerator.java` | Builds HTML strings with embedded Chart.js JavaScript |

### Flow:
```
User enters filename
      ↓
DataReader loads & parses CSV
      ↓
DataAnalyzer computes statistics
      ↓
ReportGenerator writes report.html
      ↓
User opens report.html in browser 🎉
```

---

## 🛠️ Extending the Project (Next Steps)

Once you understand the basics, try these improvements:

1. **Add more chart types** (scatter plot, histogram)
2. **Export as PDF** using a Java library like iText
3. **Add a GUI** using Java Swing or JavaFX (file chooser dialog)
4. **Support Excel files** using Apache POI library
5. **Add data filtering** (e.g., only show rows where Sales > 60000)
6. **Support semicolon-separated** files (common in Europe)

---

## 🤝 Key Java Concepts Used

- **File I/O** — `BufferedReader`, `FileReader`, `PrintWriter`
- **Collections** — `List`, `Map`, `ArrayList`, `LinkedHashMap`
- **String manipulation** — `split()`, `trim()`, `String.format()`
- **Exception handling** — `try-catch` blocks
- **Object-Oriented Programming** — multiple classes working together
- **Text Blocks** (Java 15+) — `"""..."""` for writing HTML easily

---

Happy coding! 🚀
