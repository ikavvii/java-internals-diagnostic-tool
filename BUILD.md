# Build Instructions

Complete guide to building the Java Internals Diagnostic Tool from source.

## Prerequisites

| Tool | Version | Purpose |
|------|---------|---------|
| JDK | 8 or higher | Compile Java sources |
| GCC | C99 compatible | Compile JNI native code |
| MinGW (Windows) | w64 | Provides GCC on Windows |
| Xcode CLI (macOS) | - | Provides GCC on macOS |
| build-essential (Linux) | - | Provides GCC on Linux |

**Verify installations:**
```bash
java -version
javac -version
gcc --version
```

---

## Step 1: Clone/Download the Project

```bash
git clone https://github.com/yourusername/java-internals-diagnostic-tool.git
cd java-internals-diagnostic-tool
```

---

## Step 2: Compile Java Sources

### All Platforms
```bash
mkdir -p out
javac -d out \
  src/com/javainternals/diagnostic/exceptions/*.java \
  src/com/javainternals/diagnostic/util/*.java \
  src/com/javainternals/diagnostic/core/*.java \
  src/com/javainternals/diagnostic/gui/*.java \
  src/com/javainternals/diagnostic/*.java
```

**Expected output:** No errors (silent success)

---

## Step 3: Generate JNI Header

```bash
javac -h native -d out \
  src/com/javainternals/diagnostic/core/ReflectionEngine.java
```

**Expected output:** `native/com_javainternals_diagnostic_core_ReflectionEngine.h` is created

---

## Step 4: Compile Native Library

### Windows (MinGW/GCC)
```bash
# Set JAVA_HOME if not already set
# e.g., set JAVA_HOME=C:\Users\Admin\.jdks\corretto-21.0.4

gcc -I"%JAVA_HOME%\include" ^
    -I"%JAVA_HOME%\include\win32" ^
    -I native ^
    -shared native/NativeMemory.c ^
    -o out/NativeMemory.dll
```

### Linux
```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk

gcc -I"$JAVA_HOME/include" \
    -I"$JAVA_HOME/include/linux" \
    -I native \
    -shared native/NativeMemory.c \
    -o out/libNativeMemory.so
```

### macOS
```bash
export JAVA_HOME=$(/usr/libexec/java_home)

gcc -I"$JAVA_HOME/include" \
    -I"$JAVA_HOME/include/darwin" \
    -I native \
    -shared native/NativeMemory.c \
    -o out/libNativeMemory.dylib
```

**Expected output:** `out/NativeMemory.dll` (or `.so`/`.dylib`) is created

---

## Step 5: Create JAR File

```bash
cd out
echo "Main-Class: com.javainternals.diagnostic.DiagnosticApp" > manifest.txt
jar cfm JavaInternalsDiagnostic.jar manifest.txt com/
cd ..
```

**Expected output:** `out/JavaInternalsDiagnostic.jar` is created (≈16KB)

---

## Step 6: Create Distribution Package

```bash
mkdir -p dist
cp out/JavaInternalsDiagnostic.jar dist/

# Copy platform-specific native library
cp out/NativeMemory.dll dist/           # Windows
# cp out/libNativeMemory.so dist/      # Linux
# cp out/libNativeMemory.dylib dist/   # macOS

# Create run script (Windows)
echo '@echo off' > dist/run.bat
echo 'cd "%~dp0"' >> dist/run.bat
echo 'java -Djava.library.path=. -jar JavaInternalsDiagnostic.jar' >> dist/run.bat

# Create run script (Linux/macOS)
echo '#!/bin/bash' > dist/run.sh
echo 'cd "$(dirname "$0")"' >> dist/run.sh
echo 'java -Djava.library.path=. -jar JavaInternalsDiagnostic.jar' >> dist/run.sh
chmod +x dist/run.sh
```

---

## Step 7: Run the Application

### Windows
```bash
cd dist
run.bat
# OR manually:
java -Djava.library.path=. -jar JavaInternalsDiagnostic.jar
```

### Linux/macOS
```bash
cd dist
./run.sh
# OR manually:
java -Djava.library.path=. -jar JavaInternalsDiagnostic.jar
```

---

## Troubleshooting

### "jni.h not found"
- Verify `JAVA_HOME` is set correctly
- Check that `$JAVA_HOME/include/jni.h` exists

### "UnsatisfiedLinkError: NativeMemory.dll"
- Ensure the native library is in `java.library.path`
- Verify architecture match (64-bit JDK requires 64-bit DLL)

### "Class not found" when running
- Verify `Main-Class` in manifest is correct
- Ensure all `.class` files are in the JAR

---

## Clean Build

```bash
rm -rf out dist
mkdir -p out dist
# Then follow Steps 2-7 again
```

---

## Cross-Platform Builds

To build for multiple platforms:
1. Compile Java once (platform-independent)
2. Compile native code on each target platform
3. Package platform-specific native libraries separately
4. Use `ReflectionEngine.loadNativeLibrary()` to auto-detect OS and load correct library

See `src/com/javainternals/diagnostic/core/ReflectionEngine.java` for details.
