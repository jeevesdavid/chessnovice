# ChessNovice

A Java chess engine speaking the WinBoard/XBoard (CECP) protocol.

## Prerequisites

- **JDK 21** (includes `jpackage` for building the Windows executable)
- **Apache Maven**

## Build & Test

Run commands from the repository root using `-f engine/pom.xml`:

- **Compile:**
  ```powershell
  mvn -f engine/pom.xml compile
  ```
- **Run tests:**
  ```powershell
  mvn -f engine/pom.xml test
  ```
- **Run a single test class:**
  ```powershell
  mvn -f engine/pom.xml test -Dtest=BoardTest
  ```
- **Package shaded JAR:**
  ```powershell
  mvn -f engine/pom.xml package
  ```
  Produces `engine/target/engine-<version>-shaded.jar`.

## Build Windows Executable

Using Maven (builds the shaded JAR and packages the exe):
```powershell
mvn -f engine/pom.xml package -Pexe
```

Or run the packaging script directly after `mvn package`:
```powershell
.\build-exe.ps1
```

Both produce a standalone console app in `dist/ChessNovice/` with `ChessNovice.exe` and a bundled JRE (distribute the entire `dist/ChessNovice/` folder).
