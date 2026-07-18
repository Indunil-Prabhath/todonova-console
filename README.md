# todonova-console

A console-based Task Scheduler application built in Java for the **Data Structures and
Algorithms (ICT 143-2)** practical assignment. ToDoNova demonstrates how classic data
structures and algorithms can be combined to build a real, working task-management tool.

## Project Objectives

- Demonstrate the practical application of Data Structures and Algorithms.
- Implement custom data structures from scratch.
- Apply Object-Oriented Programming principles.
- Develop a modular and maintainable Java application.

## Features

- Add, update, delete, and search for tasks
- Start and complete tasks, with start/completion dates recorded automatically
- View tasks by state: all active tasks, pending queue, in-progress, completed history
- Undo the most recent action (add, update, delete, start, or complete)
- Sort tasks by name, deadline, or priority
- Automatic priority scheduling (priority first, deadline as tiebreaker)
- Save and load tasks to/from a CSV file, so data persists between runs
- Live statistics dashboard (counts by status and by priority)

## Data Structures Used

The assignment requires at least three data structures to be implemented and justified.
ToDoNova uses five, each chosen for a specific reason:

| Data Structure                              | Where it's used                                 | Why                                                                                                                                                                                       |
| ------------------------------------------- | ----------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Dynamic Array (ArrayList)**               | `TaskManager` — the master list of active tasks | Simple O(1) append and full-list iteration; the natural fit for "all current tasks," which is read far more often than it's searched by position.                                         |
| **Singly Linked List** (`CustomLinkedList`) | `HistoryManager` — completed task history       | Task history only ever grows at one end and is read as a whole; a linked list avoids the resizing overhead of an array-backed structure and demonstrates pointer-based insertion/removal. |
| **Queue** (`CustomQueue`, FIFO)             | `QueueManager` — pending task queue             | Models "first added, first worked on" scheduling naturally: tasks are enqueued when created and dequeued/removed once started or completed.                                               |
| **Stack** (`CustomStack`, LIFO)             | `UndoManager` — undo history                    | Undo is inherently last-action-first, which is exactly what a stack provides; each undoable action is pushed as a snapshot and popped when undone.                                        |
| **Binary Search Tree** (`BinarySearchTree`) | `taskIndex` in `Main` — task lookup by ID       | Gives average-case O(log n) lookup by task ID, much faster than a linear scan once the task list grows, and demonstrates tree insert/search/delete mechanics.                             |

All four custom structures (`CustomLinkedList`, `CustomQueue`, `CustomStack`,
`BinarySearchTree`) are generic (`<T>`) and have no knowledge of the `Task` domain —
they are reusable containers, with task-specific behaviour layered on top in the
`manager` package.

## Algorithms Implemented

| Algorithm                        | Where               | Purpose                                                                                                              | Time Complexity                                     |
| -------------------------------- | ------------------- | -------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------- |
| **Merge Sort**                   | `SortingAlgorithms` | Sorts tasks by title or deadline                                                                                     | O(n log n), all cases; stable                       |
| **Binary Search**                | `SearchAlgorithms`  | Finds a task by title in a sorted list                                                                               | O(log n) average/worst                              |
| **Priority Scheduling**          | `Scheduler`         | Orders pending tasks by priority, then deadline as a tiebreaker, by supplying a multi-key `Comparator` to Merge Sort | O(n log n), inherited from Merge Sort               |
| **BST insert / search / delete** | `BinarySearchTree`  | Backs ID-based task lookup (`taskIndex`)                                                                             | O(log n) average, O(n) worst case (unbalanced tree) |

Task ID lookups (`Search Task → By ID`) use the BST index, since it is maintained
incrementally as tasks are added or removed. Title lookups (`Search Task → By Name`)
instead sort a fresh copy of the task list and run Binary Search over it, since no
index is maintained on title.

## Project Structure

```
ToDoNova/
├── Main.java                  # Entry point, composition root, console menu loop
├── model/                     # Task, Priority, Status, ActionType
├── manager/                   # TaskManager, QueueManager, HistoryManager,
│                              # UndoManager, StatisticsManager
├── datastructures/            # CustomLinkedList, CustomQueue, CustomStack,
│                              # BinarySearchTree, and their node classes
├── algorithms/                # SortingAlgorithms, SearchAlgorithms, Scheduler
├── storage/                   # TaskStorage interface, FileManager (CSV persistence)
└── exceptions/                # TaskException and its subtypes
```

Each package has a single responsibility: `model` defines what a task _is_, `manager`
classes own and mutate the various collections, `datastructures` provides generic,
domain-agnostic containers, `algorithms` provides stateless sorting/searching/scheduling
utilities, and `storage` handles persistence. `Main.java` wires everything together and
contains no business logic of its own.

## Setup and Running

### Requirements

- Java Development Kit (JDK) 17 or later

### Compile

From the project root (the directory containing this README):

```bash
find ToDoNova -name "*.java" > sources.txt
javac -d out @sources.txt
```

### Run

```bash
java -cp out Main
```

### Usage

On launch you'll see a numbered menu:

<img width="1802" height="641" alt="Main Menu" src="https://github.com/user-attachments/assets/8c4a1c7b-5791-4241-88c6-5ec64454e72b" />


Enter the number for the action you want and follow the prompts. Tasks are only
written to disk (`todonova_tasks.csv`) when you choose **13. Save Tasks**, and are
only loaded into memory when you choose **14. Load Tasks**.

## Data Persistence

Tasks are saved as plain CSV in `todonova_tasks.csv`, one task per line:

```
id,title,description,priority,deadline,status,dateCreated,dateStarted,dateCompleted
```

`dateStarted` and `dateCompleted` are written as `NULL` until a task is actually
started or completed, respectively.

## Author

Indunil Prabhath Senavirathna  
Enrollment Number: UWU/ICT/24/048

Developed as a practical assignment for ICT 143-2 (Data Structures and Algorithms),
Department of Information and Communication Technology, Uva Wellassa University of
Sri Lanka.
