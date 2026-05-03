# Usage Guide

Complete guide to using the Java Internals Diagnostic Tool.

## Getting Started

### Launch the Application

**Windows:**
```bash
cd dist
run.bat
```

**Linux/macOS:**
```bash
cd dist
./run.sh
# OR
java -Djava.library.path=. -jar JavaInternalsDiagnostic.jar
```

**Expected:** Application window appears with system LookAndFeel applied (tabs clearly visible).

---

## Main Interface

The GUI consists of:
- **Top Panel**: Class name input + Analyze/Clear buttons
- **Center**: Tabbed pane (Methods / Fields / Constructors)
- **Bottom**: Memory stats + action buttons

---

## Analyzing Classes

### Step 1: Enter Class Name
Type a fully qualified class name:
- `java.util.ArrayList`
- `java.lang.String`
- `javax.swing.JFrame`
- Or any custom class on your classpath

### Step 2: Click "Analyze Class"
The tool uses Java Reflection API to extract:
- **Constructors** (public / private / protected)
- **Fields** (all declared fields)
- **Methods** (all declared methods)

Results appear in the respective tabs.

### Step 3: Navigate Tabs
- **Methods**: Shows all methods with return types and parameters
- **Fields**: Shows all fields with types
- **Constructors**: Shows all constructors

*Tables are read-only (non-editable).*

---

## Memory Monitoring

### JVM Memory (Heap Stats)
Click **"Refresh Memory"** to see:
```
JVM Memory - Used: 12.34 MB | Free: 45.67 MB | Total: 60.00 MB | Max: 256.00 MB
```

Uses `Runtime.getRuntime()` for heap monitoring.

### Native Memory (JNI)
Click **"Native Memory (JNI)"** to see OS-level memory:
```
=== Native Memory Stats (Windows) ===
Total Physical: 16.00 GB
Available: 8.50 GB
Total Virtual: 4.00 GB
Available Virtual: 3.20 GB
```

*Cross-platform support: Windows (GlobalMemoryStatusEx), Linux/macOS (sysinfo).*

---

## Save / Load Reports

### Save Report
1. Click **"Save Report..."**
2. JFileChooser opens
3. Choose location and filename (e.g., `myreport.dat`)
4. Click **Save**

*Uses Java Object Serialization to persist ClassReport objects.*

### Load Report
1. Click **"Load Report..."**
2. JFileChooser opens
3. Select a previously saved `.dat` file
4. Click **Open**

*GUI automatically populates tables with loaded data.*

---

## Clear Button

Click **"Clear"** to reset:
- Class name input field
- All tables (Methods / Fields / Constructors)
- Memory label (back to default text)

---

## About Section

Click **"About"** to see:
- Project description
- Feature list
- Version information
- MCA project attribution

---

## Error Handling

| Scenario | Behavior |
|----------|----------|
| **Invalid class name** | Error dialog: "Class not found: [name]" |
| **JNI library not loaded** | Warning in console, JNI button shows error dialog |
| **Serialization failure** | Error dialog: "Save failed: [reason]" |
| **File not found (load)** | Error dialog: "Load failed: [reason]" |

*All errors are caught and displayed gracefully—app never crashes.*

---

## Example Workflow

1. Launch application
2. Type `java.util.ArrayList` in class name field
3. Click **Analyze Class**
4. Switch to **Methods** tab → See `add()`, `remove()`, `size()`, etc.
5. Switch to **Fields** tab → See `elementData`, `size`, etc.
6. Click **Refresh Memory** → See JVM heap stats
7. Click **Save Report...** → Save as `arraylist-report.dat`
8. Click **Clear** → Reset everything
9. Click **Load Report...** → Reopen `arraylist-report.dat`
10. All data reappears in tables!

---

## Tips

- **Custom classes**: Ensure the class is on your classpath when launching
- **Large classes**: Deep reflection can take a moment for complex classes
- **JNI**: If native library isn't loaded, JVM memory still works perfectly
- **Edits**: Tables are display-only (use Reflection API, not manual edits)

---

## Keyboard Shortcuts

| Action | Windows/Linux | macOS |
|--------|---------------|------|
| **Focus input** | `Alt + C` | `Ctrl + C` |
| **Analyze** | `Enter` (when input focused) | `Return` |
| **Close dialog** | `Enter` / `Space` | `Return` / `Space` |

---

## Screenshots (Placeholder)

*Add screenshots of:*
1. Main window with analyzed class
2. Methods tab populated
3. Memory stats displayed
4. Save/Load dialogs
5. About dialog

*To add: Place images in `docs/images/` and reference here:*
```markdown
![Main Window](docs/images/main-window.png)
```
