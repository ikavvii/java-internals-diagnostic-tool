# Java Internals Diagnostic Tool v1.0

A desktop GUI application for exploring JVM internals, Reflection API, and JNI (Java Native Interface).

## Features
- **Reflection API** - Dynamic class inspection (methods, fields, constructors)
- **JNI** - Cross-platform native memory statistics (Windows/Linux/macOS)
- **JVM Memory** - Heap monitoring with human-readable units (KB/MB/GB)
- **Serialization** - Save/Load analysis reports to/from disk
- **Swing GUI** - Intuitive interface with JTabbedPane, JTable, JFileChooser
- **Custom Exceptions** - Robust error handling (InvalidClassName, SerializationFailed, etc.)
- **Collections** - ArrayList for methods/fields/constructors, HashMap for memory stats

## Quick Start

### Windows
1. Download `JavaInternalsDiagnostic.jar` and `NativeMemory.dll`
2. Place both in same folder
3. Run: `java -Djava.library.path=. -jar JavaInternalsDiagnostic.jar`
4. Or double-click `run.bat`

### Linux/macOS
1. Compile native library for your platform (see BUILD.md)
2. Run: `java -Djava.library.path=. -jar JavaInternalsDiagnostic.jar`

## Build from Source
See [BUILD.md](BUILD.md) for detailed compilation steps (Java + JNI native code).

## Usage Guide
See [docs/USAGE.md](docs/USAGE.md) for screenshots and feature walkthrough.

## Rubric Compliance (MCA)
✅ Reflection API  
✅ JNI (Java Native Interface)  
✅ JVM Memory Concepts  
✅ Custom Exceptions  
✅ Swing GUI (JFrame, JTabbedPane, JTable)  
✅ Collections (ArrayList, HashMap)  
✅ Object Serialization  

## Technology Stack
- Java 8+ (Reflection API, Collections, Serialization)
- JNI (Java Native Interface) with cross-platform C code
- Swing (javax.swing) for GUI
- Cross-platform C (Windows API, Linux sysinfo, macOS support)

## Architecture
See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for technical documentation.

## License
MIT License - see [LICENSE](LICENSE) file.
