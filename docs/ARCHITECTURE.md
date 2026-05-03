# Architecture Documentation

Technical architecture and design of the Java Internals Diagnostic Tool.

## Overview

The application follows a **layered architecture** with clear separation of concerns between GUI, business logic, and native integration.

## Package Structure

```
src/com/javainternals/diagnostic/
├── DiagnosticApp.java          # Entry point, LookAndFeel setup, native library loading
├── core/
│   ├── ClassReport.java      # Serializable data container (methods, fields, constructors)
│   ├── JVMMemoryStats.java  # JVM heap memory statistics
│   ├── ReflectionEngine.java # Core logic: Reflection API + JNI native method
│   └── SerializationManager.java # Save/Load reports to/from disk
├── exceptions/
│   ├── DiagnosticToolException.java      # Base exception
│   ├── InvalidClassNameException.java  # Thrown for invalid class names
│   └── SerializationFailedException.java # Thrown for IO/serialization errors
├── gui/
│   └── DiagnosticGUI.java    # Swing-based user interface
└── util/
    └── MemoryUtil.java       # Byte formatting (B/KB/MB/GB/TB)
```

---

## Component Responsibilities

### 1. Entry Point (`DiagnosticApp`)
- Sets **System LookAndFeel** in static block (BEFORE any Swing component)
- Loads platform-specific native library (`NativeMemory.dll`/`.so`/`.dylib`)
- Creates and displays `DiagnosticGUI` on EDT (Event Dispatch Thread)

### 2. Core Logic (`ReflectionEngine`)
- **Reflection API**: Uses `Class.forName()` to dynamically load classes
- Extracts `Constructor<?>[]`, `Field[]`, `Method[]` via Reflection
- Populates `ClassReport` with extracted metadata
- **JNI Integration**: Declares native method `getNativeMemoryStats0()`
- Loads native library based on OS detection (`System.getProperty("os.name")`)
- Provides `getJVMMemoryStats()` using `Runtime.getRuntime()`

### 3. Data Models (`ClassReport`, `JVMMemoryStats`)
- `ClassReport`: `Serializable`, stores `ArrayList<String>` for methods/fields/constructors
- `JVMMemoryStats`: Captures JVM heap (total/free/max/used) via `Runtime`

### 4. GUI (`DiagnosticGUI`)
- Extends `JFrame`, uses `JTabbedPane` for Methods/Fields/Constructors
- `JTable` with `DefaultTableModel` (non-editable via `isCellEditable()` override)
- `JFileChooser` for Save/Load report dialogs
- `JLabel` for JVM memory display (human-readable units)
- Buttons: Analyze, Clear, Refresh Memory, Native Memory, Save, Load, About

### 5. Serialization (`SerializationManager`)
- Uses `ObjectOutputStream`/`ObjectInputStream`
- Wraps IO exceptions in custom `SerializationFailedException`

### 6. Native Code (`NativeMemory.c`)
- Implements `getNativeMemoryStats0()` via JNI
- **Cross-platform**: `#if defined(_WIN32)` for Windows API, `#else` for Linux `sysinfo()`
- `formatBytes()` function converts bytes to human-readable KB/MB/GB
- Compiled to platform-specific libraries (`.dll`/`.so`/`.dylib`)

---

## Data Flow

### Analyzing a Class
```
User Input (class name)
       ↓
[DiagnosticGUI.analyzeClass()]
       ↓
[ReflectionEngine.analyzeClass(className)]
       ↓
Class.forName(className) → Class<?> clazz
       ↓
clazz.getDeclaredConstructors() → Constructor<?>[]
clazz.getDeclaredFields() → Field[]
clazz.getDeclaredMethods() → Method[]
       ↓
Populate ClassReport (ArrayList<String> stores toString() representations)
       ↓
[DiagnosticGUI] Display in JTables (Methods/Fields/Constructors tabs)
```

### Saving a Report
```
User clicks "Save Report..."
       ↓
[JFileChooser] User selects file location
       ↓
[SerializationManager.saveReport(report, filename)]
       ↓
ObjectOutputStream → File (ClassReport serialized)
```

### Loading a Report
```
User clicks "Load Report..."
       ↓
[JFileChooser] User selects .dat file
       ↓
[SerializationManager.loadReport(filename)]
       ↓
ObjectInputStream → ClassReport (deserialized)
       ↓
[DiagnosticGUI] Populate JTables with loaded data
```

---

## JNI Integration

### Java Side
```java
public class ReflectionEngine {
    // Static block loads platform-specific library
    static { loadNativeLibrary(); }

    // Native method declaration
    private native String getNativeMemoryStats0();

    // Public wrapper with error handling
    public String getNativeMemoryStats() {
        try { return getNativeMemoryStats0(); }
        catch (UnsatisfiedLinkError e) { return "JNI not available"; }
    }
}
```

### Native Side (C)
```c
#include "jni.h"
#include "com_javainternals_diagnostic_core_ReflectionEngine.h"

#if defined(_WIN32) || defined(_WIN64)
    // Windows: Use GlobalMemoryStatusEx()
#else
    // Linux/macOS: Use sysinfo()
#endif

JNIEXPORT jstring JNICALL Java_..._getNativeMemoryStats0(JNIEnv *env, jobject obj) {
    // Get memory stats, format to human-readable string
    return (*env)->NewStringUTF(env, buffer);
}
```

### Library Loading Strategy
1. Detect OS: `System.getProperty("os.name")`
2. Detect architecture: `System.getProperty("os.arch")`
3. Load appropriate library:
   - Windows: `NativeMemory.dll`
   - Linux: `libNativeMemory.so`
   - macOS: `libNativeMemory.dylib`
4. Fallback: If loading fails, JNI features gracefully degrade

---

## Exception Hierarchy

```
Exception
    └── DiagnosticToolException (base)
            ├── InvalidClassNameException (Reflection errors)
            └── SerializationFailedException (IO/Serialization errors)

RuntimeExceptions:
    └── UnsatisfiedLinkError (JNI loading failures - caught, not thrown)
```

---

## Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| **Separate JVMMemoryStats from ClassReport** | Cleaner separation: class metadata ≠ memory stats |
| **isCellEditable() returns false** | Tables are for display only, not user-editable |
| **System LookAndFeel in static block** | Ensures L&F is set BEFORE any Swing component creation |
| **Cross-platform JNI** | Uses `#ifdef` in C code, OS detection in Java |
| **Human-readable bytes** | `MemoryUtil.formatBytes()` in Java, `formatBytes()` in C |
| **JFileChooser for Save/Load** | Intuitive file selection, user chooses location |
| **Clear button** | Resets all fields/tables/memory label to initial state |

---

## Technology Stack

| Layer | Technology | Purpose |
|-------|------------|---------|
| **Language** | Java 8+ | Core application logic |
| **GUI Framework** | Swing (javax.swing) | Desktop interface |
| **Reflection** | java.lang.reflect.* | Dynamic class inspection |
| **Native Interface** | JNI (Java Native Interface) | Bridge to C code |
| **Native Code** | C99 (GCC/MinGW) | OS-level memory stats |
| **Persistence** | Object Serialization | Save/Load reports |
| **Collections** | ArrayList, HashMap | Store metadata/memory stats |
| **Build** | javac, jar, gcc | Compile Java and C code |

---

## Threading Model

- **Main thread**: `DiagnosticApp.main()` sets LookAndFeel, loads native lib
- **EDT (Event Dispatch Thread)**: All GUI operations via `SwingUtilities.invokeLater()`
- **Native thread**: JNI C code executes in native thread, returns to Java

---

## Security Considerations

- No network operations (purely local desktop app)
- Serialization uses Java's built-in mechanism (trusted reports only)
- JNI loads libraries from `java.library.path` (user-controlled)
- No reflection on restricted packages (standard Java security)

---

## Future Enhancements

- [ ] Add screenshots to docs/USAGE.md
- [ ] Include pre-built native libraries for all platforms in dist/
- [ ] Add unit tests (JUnit)
- [ ] Support drag-and-drop of .class/.jar files
- [ ] Export reports to JSON/PDF format
- [ ] Add dark theme toggle
