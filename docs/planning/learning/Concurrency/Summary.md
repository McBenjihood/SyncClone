# Java Concurrency – Quick Reference

A compact reference for Java 21 concurrency concepts and APIs, with a focus on their application in SyncClone.

## 1. Fundamentals

| Concept | Definition |
|---|---|
| Process | Independent program instance with its own memory space. |
| Thread | Independent execution path within a process. |
| Task | Unit of work executed by a thread. |
| Concurrency | Multiple tasks making progress during overlapping periods. |
| Parallelism | Multiple tasks executing simultaneously. |
| Shared state | Data accessible by multiple threads. |
| Thread safety | Code behaves correctly when accessed by multiple threads. |

**Concurrency vs. Parallelism**

- Concurrency is about managing multiple tasks.
- Parallelism is about executing multiple tasks at the same time.

**Thread lifecycle**

Java defines six thread states:

- `NEW` – Created but not started.
- `RUNNABLE` – Running or ready to run.
- `BLOCKED` – Waiting for a monitor lock.
- `WAITING` – Waiting indefinitely for another action.
- `TIMED_WAITING` – Waiting for a specified duration.
- `TERMINATED` – Execution has finished.

## 2. Tasks and Executors

### Runnable
Represents a task without a return value.

### Callable
Represents a task that returns a result and can throw checked exceptions.

### Executor
Executes submitted tasks.

### ExecutorService
Manages task execution, worker threads, task submission and lifecycle.

### Thread Pool
A reusable collection of worker threads that execute submitted tasks.

### Future
Represents the result of an asynchronous task.

Useful operations:
- `get()` – Retrieve the result; blocks until available.
- `cancel()` – Request cancellation.
- `isDone()` – Check whether execution has completed.

### CompletableFuture
Supports asynchronous computations, chaining operations and combining results.

### Executor Lifecycle

- `shutdown()` – Stop accepting new tasks; allow submitted tasks to finish.
- `shutdownNow()` – Request interruption of active tasks and return queued tasks that never started.
- `awaitTermination()` – Wait for termination.

**Execution flow**

```mermaid
flowchart TD
    A[Task Submission] --> B[ExecutorService]
    B --> C[Task Queue]
    C --> D[Worker Threads]
    D --> E[Task Execution]
    E --> F[Result / Future]
```

## 3. Thread Safety

### Race Condition
Occurs when the result depends on the timing or ordering of concurrent operations.

### Critical Section
Code accessing shared resources that requires synchronization.

### Atomicity
An operation is atomic when it happens as one indivisible operation from the perspective of other threads.

### Mutual Exclusion
Ensures only one thread at a time can access a protected critical section using the same lock.

### Synchronization

| Mechanism | Purpose |
|---|---|
| `synchronized` | Mutual exclusion and memory visibility. |
| `volatile` | Visibility and ordering guarantees for a variable. |
| `AtomicInteger` | Atomic operations on an integer. |
| `ReentrantLock` | Explicit locking with additional capabilities. |

**Important distinctions**

- `volatile` does not make compound operations atomic.
- `synchronized` protects critical sections.
- Atomic classes provide atomic operations, not automatic protection for arbitrary sequences.
- Immutability and thread confinement can eliminate the need for synchronization.

### Java Memory Model (JMM)

Defines how threads interact through memory and which values are visible to other threads.

**Happens-before:** A relationship guaranteeing that certain actions in one thread are visible and ordered before actions in another thread.

Important happens-before relationships:

- Actions before `Thread.start()` happen-before actions in the started thread.
- Actions before a successful `Thread.join()` return are visible to the joining thread.
- Releasing a monitor happens-before a subsequent acquisition of that monitor.
- A volatile write happens-before a subsequent read of that variable.
- Actions before submitting a task to an Executor happen-before its execution begins.

Reference: [Java Language Specification – Chapter 17](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html).

## 4. Concurrent Collections

Collections designed for concurrent access.

| Collection | Purpose |
|---|---|
| `ConcurrentHashMap` | Thread-safe key-value storage. |
| `BlockingQueue` | Thread-safe queue with blocking operations. |
| `ConcurrentLinkedQueue` | Non-blocking concurrent queue. |
| `CopyOnWriteArrayList` | Read-heavy lists with infrequent modifications. |

**Important:** Thread-safe collections do not automatically make multi-step operations atomic.

### BlockingQueue

Used for communication and coordination between producers and consumers.

| Method | Behaviour |
|---|---|
| `put()` | Inserts; waits if full. |
| `take()` | Retrieves; waits if empty. |
| `offer()` | Attempts insertion without waiting indefinitely. |
| `poll()` | Attempts retrieval without waiting indefinitely. |

**Producer-consumer pattern**

```mermaid
flowchart TD
    A[Producer] --> B[BlockingQueue]
    C[Producer] --> B
    B --> D[Consumer]
    B --> E[Consumer]
    D --> F[Process Task]
    E --> F
```

**Backpressure:** Slows or blocks producers when consumers cannot process incoming work fast enough. Bounded queues are useful for controlling resource consumption.

## 5. Locks and Coordination

### Lock
Controls access to shared resources.

### ReentrantLock
Explicit lock implementation offering:
- Timed lock acquisition.
- Interruptible lock acquisition.
- Optional fairness.
- Multiple condition variables.

### Deadlock
Occurs when threads wait indefinitely for resources held by each other.

Four common conditions:
1. Mutual exclusion.
2. Hold and wait.
3. No preemption.
4. Circular wait.

**Prevention:** Consistent lock ordering, avoiding unnecessary nested locks and using timeouts where appropriate.

### Starvation
A thread is repeatedly denied access to resources or execution time.

### Livelock
Threads remain active but repeatedly react to each other without making progress.

## 6. Interruption and Cancellation

Java uses cooperative interruption to request that a thread stop its work.

- `interrupt()` – Sends an interruption request.
- `isInterrupted()` – Checks the interrupt status.
- `Thread.interrupted()` – Checks and clears the current thread's interrupt status.

Blocking operations such as `sleep()` and `BlockingQueue.take()` may throw `InterruptedException`.

**Important:** Interruption is a request, not forced termination. Tasks should respond to it and clean up resources.

When catching `InterruptedException`, either propagate it or restore the interrupt status if it cannot be propagated.

## 7. Virtual Threads (Java 21)

Lightweight threads managed by the JVM.

| Platform Threads | Virtual Threads |
|---|---|
| OS-managed | JVM-managed |
| More expensive to create | Cheap to create |
| Suitable for general workloads | Particularly useful for blocking I/O |
| Limited practical quantities | Supports very large numbers of concurrent tasks |

Useful for:
- Many concurrent network connections.
- Blocking I/O operations.
- High numbers of independent tasks.

**Important:** Virtual threads do not eliminate race conditions, synchronization requirements or resource limits.

Reference: [Oracle – Virtual Threads](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html).

## 8. SyncClone – Practical Application

| Component | Relevant concurrency concepts |
|---|---|
| `SyncFolderWatcher` | Background tasks, interruption, shutdown. |
| Filesystem event processing | BlockingQueue, producer-consumer. |
| File index | ConcurrentHashMap, synchronization, atomicity. |
| File hashing | Executors, independent tasks. |
| File transfers | Concurrent tasks, cancellation, timeouts. |
| Network handlers | Executors, virtual threads, interruption. |
| Multiple peers | Coordination, shared state, thread safety. |

### Suggested architecture

```mermaid
flowchart TD
    subgraph Sources
        A[Filesystem Watcher]
        B[Network Handlers]
        C[Initial Directory Scan]
    end

    subgraph Coordination
        D[BlockingQueue]
    end

    subgraph Processing
        E[Event Processor]
        F[File Operation Workers]
    end

    subgraph State
        G[File Index]
        H[Path Coordination]
    end

    A --> D
    B --> D
    C --> F
    D --> E
    E --> G
    E --> F
    F --> H
    H --> G
```

**Design principles**

1. Separate event detection from event processing.
2. Establish clear ownership of shared state.
3. Serialize file-index updates initially.
4. Allow independent file operations to run concurrently.
5. Prevent conflicting operations on the same path.
6. Support interruption and graceful shutdown.

---

## 9. API Lookup

| API | Package |
|---|---|
| `Runnable`, `Callable` | `java.lang` / `java.util.concurrent` |
| `Thread` | `java.lang` |
| `ExecutorService` | `java.util.concurrent` |
| `Future`, `CompletableFuture` | `java.util.concurrent` |
| `ConcurrentHashMap` | `java.util.concurrent` |
| `BlockingQueue` | `java.util.concurrent` |
| `AtomicInteger` | `java.util.concurrent.atomic` |
| `ReentrantLock` | `java.util.concurrent.locks` |

## 10. Further Reading

- [Oracle – Concurrency Tutorial](https://docs.oracle.com/javase/tutorial/essential/concurrency/) – Fundamentals and explanations.
- [Java 21 – Concurrency API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/package-summary.html) – Official API reference.
- [ExecutorService Documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ExecutorService.html) – Execution and lifecycle.
- [Jenkov – Java Concurrency](https://jenkov.com/tutorials/java-concurrency/index.html) – Additional explanations and examples.
- [Java Concurrency in Practice](https://jcip.net/) – Deeper theoretical reference.

**Core principle:** Concurrency is about controlling which tasks can execute simultaneously, which data they can access, how they coordinate and how they terminate safely.