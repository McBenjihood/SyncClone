# Java NIO `WatchService` — Quick Reference

`WatchService` monitors registered directories for file system changes. Instead of using callbacks, it places triggered directory tokens (`WatchKey`) into an internal queue for your application to retrieve and process.

---

## 1. Core Components

| Component | Role | Key API / Creation |
| :--- | :--- | :--- |
| **`WatchService`** | Central manager holding a queue of directories that have pending events. | `FileSystems.getDefault().newWatchService()` |
| **`Path`** | The directory being monitored. | `path.register(watchService, kinds...)` |
| **`WatchKey`** | Represents a single directory's registration. Tracks the folder's state and holds its list of occurred events. | Returned by `register()`, `poll()`, or `take()` |
| **`WatchEvent<?>`** | A single change event inside a `WatchKey`. | `event.kind()` (what happened)<br>`event.context()` (relative file `Path`) |

### `StandardWatchEventKinds` (Event Types)
* **`ENTRY_CREATE`**: A new file/directory was created, or renamed/moved into the directory.
* **`ENTRY_MODIFY`**: An existing entry was modified (trigger frequency and attribute changes vary by OS).
* **`ENTRY_DELETE`**: An entry was deleted, moved, or renamed out of the directory.
* **`OVERFLOW`**: Indicates events may have been lost or discarded (subscribed to implicitly).

---

## 2. Architecture & Queue Model

* The **`WatchService` queue** holds **`WatchKey`s** (indicating *which directory* had activity).
* Each **`WatchKey`** holds **`WatchEvent`s** (indicating *which files* changed and how).

```mermaid
flowchart LR
    subgraph Dirs["Watched Directories"]
        D1["📁 Dir A"]
        D2["📁 Dir B"]
    end

    subgraph Keys["WatchKeys (1 per directory)"]
        K1["🎫 WatchKey A<br/>Events: [file1 CREATED, file2 MODIFIED]"]
        K2["🎫 WatchKey B<br/>Events: (none)"]
    end

    subgraph Service["WatchService"]
        Q["📥 Signalled Queue<br/>[ WatchKey A ]"]
    end

    Consumer["Consumer<br/>take() / poll()"]

    D1 -- "Change occurs" --> K1
    D2 -- "Idle" --> K2
    K1 -- "Enters queue" --> Q
    Q -- "Returns Key A" --> Consumer
```

---

## 3. Retrieving Keys from the Queue

| Method | Behavior | Returns |
| :--- | :--- | :--- |
| **`watchService.poll()`** | Non-blocking; checks queue and returns immediately. | Next `WatchKey`, or `null` if queue is empty. |
| **`watchService.poll(timeout, unit)`** | Waits up to the specified time for an event. | Next `WatchKey`, or `null` if timeout expires. |
| **`watchService.take()`** | Waits indefinitely until an event occurs. | Next `WatchKey`. |

---

## 4. `WatchKey` Lifecycle & `reset()`

A `WatchKey` transitions through the following states:

1. **Ready** *(Initial)*: Actively watching its directory. Not in the `WatchService` queue.
2. **Signalled** *(Queued)*: An event occurred, so the key is placed into the `WatchService` queue. Additional events in the same directory attach to this key without adding duplicate keys to the queue.
3. **Processing** *(Dequeued)*: Retrieved via `take()` or `poll()`. Events are read and cleared from the key via `key.pollEvents()`.
4. **Reset**: Calling `key.reset()` puts the key back into the **Ready** state so it can be queued again for future events (or immediately re-queues it if new events arrived during processing).
5. **Invalid**: `key.reset()` returns `false` if the watched directory is deleted/inaccessible, `key.cancel()` is called, or the `WatchService` is closed.

```mermaid
sequenceDiagram
    participant Dir as 📁 Watched Directory
    participant Key as 🎫 WatchKey
    participant WS as 🛡️ WatchService (Queue)
    participant App as ⚙️ Consumer

    Note over Key: State: READY
    App->>WS: take() / poll()

    Dir->>Key: File change occurs
    Note over Key: Stores WatchEvent(s)
    Key->>WS: Enters queue (State: SIGNALLED)

    WS-->>App: Returns WatchKey
    Note over Key: Removed from queue

    App->>Key: key.pollEvents()
    Key-->>App: Returns & clears event list

    App->>Key: key.reset()
    Note over Key: Returns to READY state<br/>(returns false if invalid)
```

---

## 5. Quick Gotchas
* **Always call `key.reset()`**: Forgetting to reset leaves the key stuck out of the Ready state, and no future events for that directory will be reported.
* **Not recursive**: Registering a `Path` only watches its direct children, not nested subdirectories.
* **Relative context**: `event.context()` only returns the entry's name as a relative `Path`, not the full path. Combine it with `(Path) key.watchable()` if the full path is needed.
* **OS differences**: Event timing and duplicate `ENTRY_MODIFY` triggers depend on the underlying operating system's file watcher implementation.