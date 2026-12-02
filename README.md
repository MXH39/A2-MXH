# PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management System

A Java project for PROG2004 (Object Oriented Programming), Assessment 2.
The system models the core skeleton of a theme park: staff operate attractions
(rides and shows), visitors queue up and get served in cycles, the park manages
all attractions, data can be backed up to and restored from a file, and
attractions can run concurrently.

> Note: rename this project folder to `A2-<your MySCU username>` (e.g. `A2-lfolkman`)
> before zipping and submitting.

## How to compile and run

```
javac src/*.java
java -cp src AssignmentTwo
```

Or open the project in IntelliJ IDEA and run `AssignmentTwo.main`.

## Project structure (all classes live in `src/`)

| Class | Responsibility |
|---|---|
| `AssignmentTwo` | Main class: a scripted simulation demonstrating all eight parts |
| `Staff` | A park employee who operates attractions and performs inspections |
| `Visitor` | A park guest; comparable by age; identity based on ID |
| `VisitorNameAgeComparator` | Comparator sorting visitors by name, then age |
| `Inspectable` | Interface: anything a staff member can inspect and close temporarily |
| `Toilet` | An inspectable park facility that is not an attraction |
| `Attraction` | Abstract base class: shared state/behaviour for rides and shows |
| `Ride` | An attraction that runs a cycle only when visitors are waiting |
| `Show` | An attraction that runs a cycle even with an empty queue |
| `Park` | Manages all attractions (map by ID) and park-wide visitor statistics |
| `ParkPersistence` | Saves a park to a text file and restores it, handling file errors |
| `AttractionRunner` | Runnable task that lets one attraction run cycles concurrently |

## The eight parts

1. **Park people modelling (5%)** - `Staff`, `Visitor` with encapsulation,
   `toString`, `equals`/`hashCode` and age-based ordering (`Comparable`).
2. **Attraction modelling (15%)** - abstract `Attraction`, concrete `Ride`/`Show`,
   plus the `Inspectable` contract shared with the non-attraction `Toilet`.
3. **Waiting queue (7.5%)** - FIFO queue per attraction using `LinkedList`.
4. **Service history (7.5%)** - served visitors stored in an `ArrayList`, with
   sorting by age (`Comparable`) and by name then age (`Comparator`).
5. **Attraction operation (12.5%)** - cycle-based service; `Ride` refuses to run
   when empty/closed, `Show` always runs with an operator; cycle counts recorded.
6. **Park management (7.5%)** - `HashMap` for fast lookup by attraction ID and a
   `HashSet` for counting distinct visitors park-wide.
7. **Backup and restore (15%)** - comma-separated text records, try-with-resources,
   graceful handling of missing/corrupt files.
8. **Concurrent operation (10%)** - attractions run simultaneously on an
   `ExecutorService` thread pool, updating a thread-safe park-wide counter.

## Design decisions (video talking points)

- **Encapsulation**: all fields are `private`; state changes go through methods
  that validate input and log what happened, so objects can never be put into
  an invalid state from outside.
- **Inheritance + abstraction**: `Attraction` is `abstract` (cannot be
  instantiated); shared queue/history/operator logic is written once there,
  while each subclass supplies its own rule for whether a cycle may run.
- **Interface**: `Inspectable` lets `Staff.performInspection()` work on any
  inspectable thing (rides today, toilets, future car parks) even though those
  classes share no ancestor.
- **Collections**: `LinkedList` (FIFO queue), `ArrayList` (history that grows and
  is traversed/sorted), `HashMap` (O(1) lookup by ID), `HashSet` (duplicate-free
  distinct-visitor counting), relying on `Visitor.equals`/`hashCode`.
- **I/O**: comma-separated text records; try-with-resources guarantees streams
  are closed; malformed lines are reported and skipped instead of crashing.
- **Concurrency**: `ExecutorService` manages worker threads; the shared
  park-wide counter uses `AtomicInteger` so concurrent updates never lose a count.
