# Java Internals Diagnostic Tool

![Java](https://img.shields.io/badge/Java-8+-blue.svg)
![Platform](https://img.shields.io/badge/Platform-Windows|Linux|macOS-lightgrey.svg)
![License](https://img.shields.io/badge/License-MIT-green.svg)

A desktop GUI application for exploring JVM internals, Reflection API, and JNI (Java Native Interface). Built for MCA-level demonstration with comprehensive features.

## Features

- **Reflection API** - Dynamic class inspection (methods, fields, constructors) using `Class.forName()`
- **JNI (Java Native Interface)** - Cross-platform native memory statistics (Windows/Linux/macOS)
- **JVM Memory Monitoring** - Heap stats with human-readable units (KB/MB/GB) via `Runtime.getRuntime()`
- **Object Serialization** - Save/Load analysis reports to/from disk
- **Swing GUI** - Intuitive interface with `JTabbedPane`, `JTable`, `JFileChooser`, About section
- **Custom Exceptions** - Robust error handling (`InvalidClassNameException`, `SerializationFailedException`, etc.)
- **Collections** - `ArrayList` for methods/fields/constructors, `HashMap` for memory stats

## Project Structure

```
java-internals-diagnostic-tool/
├── src/com/javainternals/diagnostic/
│   ├── DiagnosticApp.java          # Main entry point
│   ├── core/
│   │   ├── ClassReport.java      # Serializable data class
│   │   ├── JVMMemoryStats.java  # JVM memory stats
│   │   ├── ReflectionEngine.java # Reflection + JNI native method
│   │   └── SerializationManager.java
│   ├── exceptions/
│   │   ├── DiagnosticToolException.java
│   │   ├── InvalidClassNameException.java
│   │   └── SerializationFailedException.java
│   ├── gui/
│   │   └── DiagnosticGUI.java    # Swing interface
│   └── util/
│       └── MemoryUtil.java       # Byte formatting (KB/MB/GB)
├── native/
│   └── NativeMemory.c            # JNI C code (cross-platform)
├── out/                          # Compiled classes & JAR (gitignored)
├── dist/                         # Distribution package (gitignored)
├── docs/
│   ├── ARCHITECTURE.md
│   └── USAGE.md
├── BUILD.md
├── .gitignore
└── README.md
```

## Quick Start

### Prerequisites
- JDK 8 or higher
- GCC (MinGW on Windows, native on Linux/macOS)

### Build & Run (Windows)

```bash
# Compile Java sources
javac -d out src/com/javainternals/diagnostic/exceptions/*.java ^
  src/com/javainternals/diagnostic/util/*.java ^
  src/com/javainternals/diagnostic/core/*.java ^
  src/com/javainternals/diagnostic/gui/*.java ^
  src/com/javainternals/diagnostic/*.java

# Generate JNI header
javac -h native -d out src/com/javainternals/diagnostic/core/ReflectionEngine.java

# Compile native library (Windows)
gcc -I"%JAVA_HOME%\include" -I"%JAVA_HOME%\include\win32" ^
    -I native -shared native/NativeMemory.c -o out/NativeMemory.dll

# Create JAR
cd out
echo "Main-Class: com.javainternals.diagnostic.DiagnosticApp" > manifest.txt
jar cfm JavaInternalsDiagnostic.jar manifest.txt com/
cd ..

# Run
java -Djava.library.path=out -jar out/JavaInternalsDiagnostic.jar
```

For detailed build instructions (Linux/macOS), see [BUILD.md](BUILD.md).

## Usage Guide

See [docs/USAGE.md](docs/USAGE.md) for screenshots and feature walkthrough.

**Basic Workflow:**
1. Launch the application
2. Enter a fully qualified class name (e.g., `java.util.ArrayList`, `java.lang.String`)
3. Click "Analyze Class" to see methods, fields, and constructors
4. Use tabs to switch between Methods, Fields, and Constructors
5. Click "Refresh Memory" for JVM heap stats
6. Click "Native Memory (JNI)" for OS-level memory stats
7. Use "Save Report..." and "Load Report..." to persist analysis

## Technologies Used

| Technology | Purpose |
|-------------|---------|
| Java Reflection API | Dynamic class inspection at runtime |
| JNI (Java Native Interface) | Bridge to native C code for OS memory stats |
| Swing (Javax.swing) | Desktop GUI framework |
| Object Serialization | Persist analysis reports to disk |
| Collections (ArrayList, HashMap) | Store and manipulate class metadata |
| Cross-platform C | Native memory stats (Windows API, Linux sysinfo) |

## Rubric Compliance (MCA)

✅ **Reflection API** - `Class.forName()`, `getDeclaredMethods()`, `getDeclaredFields()`, `getDeclaredConstructors()`  
✅ **JNI** - Native method declaration, C implementation, cross-platform support  
✅ **JVM Memory Concepts** - `Runtime.getRuntime()` for heap stats, separate `JVMMemoryStats` class  
✅ **Custom Exceptions** - `DiagnosticToolException`, `InvalidClassNameException`, `SerializationFailedException`  
✅ **AWT/Swing GUI** - `JFrame`, `JTabbedPane`, `JTable`, `JFileChooser`, system LookAndFeel  
✅ **Collections** - `ArrayList<String>` for methods/fields/constructors, `HashMap<String, Long>` for memory stats  
✅ **Object Serialization** - `ObjectOutputStream`/`ObjectInputStream` for save/load reports  

## Architecture

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for detailed technical documentation.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Author

**MCA Project Demonstration** - Java Internals Diagnostic Tool  
Version 1.0 | May 2026
