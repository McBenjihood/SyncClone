# `try-with-resources` Quick Reference

Automatically closes external resources (OS file handles, network sockets, DB connections) when exiting a `try` block—whether it completes normally or throws an exception.

* **Why:** The Garbage Collector only frees JVM *memory*, not OS handles or buffers. Failing to close resources causes resource leaks (e.g., `"Too many open files"`, exhausted DB pools).
* **Requirement:** Any resource used in `try (...)` must implement `java.lang.AutoCloseable` (or `java.io.Closeable`).

---

## Syntax

```java
// 1. Standard (Java 7+) — single or multiple resources separated by ';'
try (BufferedReader br = new BufferedReader(new FileReader("in.txt"));
     BufferedWriter bw = new BufferedWriter(new FileWriter("out.txt"))) {
    // use br and bw
} catch (IOException e) {
    // resources are ALREADY closed here
}

// 2. Existing variable (Java 9+) — must be final or effectively final
Scanner sc = new Scanner(path);
try (sc) {
    // use sc
}
```

### Custom `AutoCloseable` Template
```java
class MyResource implements AutoCloseable {
    @Override
    public void close() throws Exception {
        // cleanup logic
    }
}
```

---

## Execution Lifecycle

```mermaid
flowchart TD
    A["1. Init resources (Left → Right)"] -- "Init fails" --> C
    A -- "Success" --> B["2. Execute try block"]
    B -- "Finishes or throws Ex1" --> C["3. Auto-close opened resources (Right → Left)"]
    C -- "close() throws Ex2" --> D["Attach Ex2 to Ex1 as Suppressed"]
    C -- "Success" --> E["4. Run catch / finally"]
    D --> E
```

### Key Behavioral Rules
* **Init Order:** Left-to-right. If a later resource fails to initialize, all previously initialized resources in the header are still closed.
* **Close Order:** **Reverse** (Right-to-left / LIFO). Innermost/dependent wrappers close first.
* **Timing:** `.close()` runs **before** any `catch` or `finally` block executes.
* **Suppressed Exceptions:** If both the `try` block (`Ex1`) and `.close()` (`Ex2`) throw, `Ex1` is thrown as the primary exception and `Ex2` is attached to it (inspect via `e.getSuppressed()`). All remaining resources still get closed.

---

## Quick Lookup: When to Use vs. Watch Out

| Use `try-with-resources` | Do NOT use / Watch Out |
| :--- | :--- |
| **File I/O:** `InputStream`, `OutputStream`, `Reader`, `Writer` | **Factory methods:** Don't close a resource you intend to return open to the caller. |
| **JDBC:** `Connection`, `Statement`, `PreparedStatement`, `ResultSet` | **In-memory `Stream`s:** `list.stream()` holds no OS handles (no need to close). |
| **I/O Streams:** `Files.lines(path)`, `Files.walk(path)`, `Files.list(path)` | **`Scanner(System.in)`:** Closing it closes `System.in` globally for the entire JVM. |
| **Networking:** `Socket`, `ServerSocket`, HTTP response streams | **Reassigned variables:** Variables passed into `try (var)` (Java 9+) cannot be reassigned. |