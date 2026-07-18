import model.*;
import manager.*;
import datastructures.BinarySearchTree;
import algorithms.*;
import storage.*;
import exceptions.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * Application entry point and composition root for ToDoNova.
 *
 * Responsibilities:
 * - Construct and wire together every manager, structure, and
 * storage implementation (the object graph) exactly once, at
 * startup.
 * - Run the console menu loop: display options, read user input,
 * dispatch to the appropriate handler method.
 * - Catch and report domain exceptions (TaskException subtypes) at
 * the point closest to the user, so the application can recover
 * gracefully and continue running after any single failed action.
 *
 * Main.java deliberately contains almost no business logic itself —
 * every rule (duplicate detection, undo semantics, sorting, search)
 * lives in the class specifically responsible for it. This class
 * only orchestrates.
 */
public class Main {

  private static final Scanner scanner = new Scanner(System.in);
  private static int nextTaskId = 1;

  private static TaskManager taskManager;
  private static QueueManager queueManager;
  private static HistoryManager historyManager;
  private static UndoManager undoManager;
  private static StatisticsManager statisticsManager;
  private static BinarySearchTree<Task> taskIndex; // BST keyed by Task's natural ordering (id)
  private static TaskStorage storage;

  public static void main(String[] args) {
    taskManager = new TaskManager();
    queueManager = new QueueManager();
    historyManager = new HistoryManager();
    undoManager = new UndoManager();
    statisticsManager = new StatisticsManager(taskManager);
    taskIndex = new BinarySearchTree<>();
    storage = new FileManager("todonova_tasks.csv");

    System.out.println("\n=== Welcome to ToDoNova ===");
    runMenuLoop();
    System.out.println("Goodbye!");
  }

  private static void runMenuLoop() {
    boolean running = true;
    while (running) {
      printMenu();
      int choice = readInt("Enter your choice: ");
      System.out.println();

      switch (choice) {
        case 1 -> handleAddTask();
        case 2 -> handleViewAllTasks();
        case 3 -> handleSearchTask();
        case 4 -> handleUpdateTask();
        case 5 -> handleDeleteTask();
        case 6 -> handleStartTask();
        case 7 -> handleCompleteTask();
        case 8 -> handleViewPendingQueue();
        case 9 -> handleViewInProgressTasks();
        case 10 -> handleViewHistory();
        case 11 -> handleUndo();
        case 12 -> handleSortTasks();
        case 13 -> handleSaveTasks();
        case 14 -> handleLoadTasks();
        case 15 -> handleStatistics();
        case 16 -> running = false;
        default -> System.out.println("Invalid choice. Please try again.");
      }
    }
  }

  private static void printMenu() {
    System.out.println("""

        ========== ToDoNova Main Menu ==========
         1. Add Task
         2. View All Tasks
         3. Search Task
         4. Update Task
         5. Delete Task
         6. Start Task
         7. Complete Task
         8. View Pending Tasks
         9. View In Progress Tasks
        10. View Completed Tasks History
        11. Undo Last Action
        12. Sort Tasks
        13. Save Tasks
        14. Load Tasks
        15. Display Statistics
        16. Exit
        =========================================""");
  }

  /**
   * Prints a list of tasks with a blank line between each one, so
   * consecutive tasks' multi-line details don't run together on
   * screen. Used by every handler that displays more than one task
   * at a time (View All Tasks, Pending Queue, In Progress, History,
   * Sort Tasks), so the spacing stays consistent everywhere a task
   * list is shown.
   */
  private static void printTaskList(List<Task> tasks) {
    for (int i = 0; i < tasks.size(); i++) {
      if (i > 0) {
        System.out.println();
      }
      System.out.println(tasks.get(i));
    }
  }

  private static void handleAddTask() {
    System.out.println("--- Add Task ---");
    String title = readLine("Title: ");
    String description = readLine("Description: ");
    Priority priority = readPriority();
    LocalDate deadline = readDate("Deadline (YYYY-MM-DD): ");

    Task task = new Task(nextTaskId++, title, description, priority, deadline);

    try {
      taskManager.addTask(task); // ArrayList-backed active task list
      queueManager.addToPending(task); // FIFO pending queue
      taskIndex.insert(task); // BST index, keyed by task id
      System.out.println();
      System.out.println("Task added successfully:");
      System.out.println(task);
    } catch (DuplicateTaskException e) {
      System.out.println("Error: " + e.getMessage());
    }
  }

  private static void handleViewAllTasks() {
    System.out.println("--- All Active Tasks ---");
    // "Active" excludes COMPLETED tasks — those have their own
    // dedicated view (10. View Completed Tasks History), backed by
    // HistoryManager. Without this filter, a completed task would
    // still show here too, since completing a task only changes its
    // status; TaskManager keeps it in the list rather than removing it.
    List<Task> tasks = new ArrayList<>();
    for (Task task : taskManager.getAllTasks()) {
      if (task.getStatus() != Status.COMPLETED) {
        tasks.add(task);
      }
    }
    if (tasks.isEmpty()) {
      System.out.println("No active tasks.");
      return;
    }
    printTaskList(tasks);
  }

  private static void handleSearchTask() {
    System.out.println("--- Search Task ---");
    System.out.println("1. By ID   2. By Name");
    int mode = readInt("Choose: ");

    if (mode == 1) {
      // ID lookups use the BST index (taskIndex), which is kept
      // sorted incrementally as tasks are added/removed. This avoids
      // re-sorting on every search, so it's the more efficient choice
      // whenever a maintained index is available.
      int id = readInt("Enter Task ID: ");
      Task probe = new Task(id, "probe", "", Priority.LOW, LocalDate.now());
      Task result = taskIndex.search(probe);
      System.out.println();
      if (result == null) {
        System.out.println("Task not found.");
      } else {
        System.out.println(result);
      }
    } else if (mode == 2) {
      // No index is maintained on title, so we fall back to Binary
      // Search on a freshly sorted copy of the task list.
      String name = readLine("Enter Task Name: ");
      List<Task> tasks = new ArrayList<>(taskManager.getAllTasks());
      tasks.sort(Comparator.comparing(Task::getTitle));
      List<String> titles = tasks.stream().map(Task::getTitle).toList();
      int index = SearchAlgorithms.binarySearch(titles, name);
      System.out.println();
      if (index == -1) {
        System.out.println("Task not found.");
      } else {
        System.out.println(tasks.get(index));
      }
    } else {
      System.out.println("Invalid option.");
    }
  }

  private static void handleUpdateTask() {
    System.out.println("--- Update Task ---");
    int id = readInt("Enter Task ID to update: ");

    try {
      Task task = taskManager.getTask(id);

      // Capture the snapshot BEFORE mutating — the undo stack must
      // hold the pre-change state, or reversing this action later
      // would just restore the already-updated values.
      undoManager.recordUpdate(task);

      String newTitle = readLine("New Title (leave blank to keep '" + task.getTitle() + "'): ");
      if (!newTitle.isBlank()) {
        task.setTitle(newTitle);
      }
      String newDescription = readLine("New Description: ");
      if (!newDescription.isBlank()) {
        task.setDescription(newDescription);
      }

      System.out.println("Change priority? (y/n): ");
      if (readLine("").equalsIgnoreCase("y")) {
        task.setPriority(readPriority());
      }

      System.out.println();
      System.out.println("Task updated:");
      System.out.println(task);
    } catch (TaskNotFoundException e) {
      System.out.println("Error: " + e.getMessage());
    }
  }

  private static void handleDeleteTask() {
    System.out.println("--- Delete Task ---");
    int id = readInt("Enter Task ID to delete: ");

    try {
      Task deleted = taskManager.deleteTask(id);
      taskIndex.delete(deleted); // keep BST index in sync
      removeFromPendingQueue(id); // keep the pending queue in sync
      historyManager.removeFromHistory(id); // a deleted task should not linger in history either
      undoManager.recordDelete(deleted);
      System.out.println();
      System.out.println("Task deleted:");
      System.out.println(deleted);
    } catch (TaskNotFoundException e) {
      System.out.println("Error: " + e.getMessage());
    }
  }

  /**
   * Transitions a task from PENDING to IN_PROGRESS ("starting" it).
   * Only PENDING tasks can be started — a task already IN_PROGRESS or
   * COMPLETED has no meaningful "start" action to perform.
   *
   * A started task is removed from the pending queue (it's no longer
   * "waiting to begin" — someone is actively working on it now),
   * mirroring exactly how handleCompleteTask() removes a completed
   * task from the queue.
   */
  private static void handleStartTask() {
    System.out.println("--- Start Task ---");
    int id = readInt("Enter Task ID to start: ");

    try {
      Task task = taskManager.getTask(id);

      if (task.getStatus() != Status.PENDING) {
        System.out.println("Only PENDING tasks can be started. Current status: " + task.getStatus());
        return;
      }

      undoManager.recordStart(task); // snapshot BEFORE mutation
      task.markStarted(); // sets status to IN_PROGRESS and stamps today's start date
      removeFromPendingQueue(id); // no longer "waiting to start"
      System.out.println();
      System.out.println("Task started:");
      System.out.println(task);
    } catch (TaskNotFoundException e) {
      System.out.println("Error: " + e.getMessage());
    }
  }

  private static void handleCompleteTask() {
    System.out.println("--- Complete Task ---");
    int id = readInt("Enter Task ID to complete: ");

    try {
      Task task = taskManager.getTask(id);
      undoManager.recordCompletion(task); // snapshot BEFORE mutation
      task.markCompleted();
      removeFromPendingQueue(id); // a completed task is no longer pending
      historyManager.addToHistory(task);
      System.out.println();
      System.out.println("Task marked completed:");
      System.out.println(task);
    } catch (TaskNotFoundException e) {
      System.out.println("Error: " + e.getMessage());
    }
  }

  /**
   * Removes a task from the pending queue by ID, if present. Necessary
   * because CustomQueue intentionally exposes no direct "remove by
   * value" operation, staying true to strict FIFO access. We rebuild
   * the queue excluding the target task, reusing the same
   * drain-and-rebuild approach as QueueManager.viewPendingQueue().
   *
   * Shared by handleDeleteTask() and handleCompleteTask(), since both
   * actions mean a task should no longer be considered "pending."
   */
  private static void removeFromPendingQueue(int taskId) {
    List<Task> remaining = queueManager.viewPendingQueue().stream()
        .filter(t -> t.getId() != taskId)
        .toList();

    while (!queueManager.isEmpty()) {
      try {
        queueManager.getNextTask();
      } catch (TaskNotFoundException e) {
        break; // isEmpty() already guards this; defensive only
      }
    }
    remaining.forEach(queueManager::addToPending);
  }

  private static void handleViewPendingQueue() {
    System.out.println("--- Pending Tasks ---");
    List<Task> pending = queueManager.viewPendingQueue();
    if (pending.isEmpty()) {
      System.out.println("No pending tasks.");
      return;
    }
    printTaskList(pending);
  }

  private static void handleViewInProgressTasks() {
    System.out.println("--- Tasks In Progress ---");
    List<Task> inProgress = taskManager.getTasksByStatus(Status.IN_PROGRESS);
    if (inProgress.isEmpty()) {
      System.out.println("No tasks are currently in progress.");
      return;
    }
    printTaskList(inProgress);
  }

  private static void handleViewHistory() {
    System.out.println("--- Completed Task History (most recent first) ---");
    List<Task> history = historyManager.getHistory();
    if (history.isEmpty()) {
      System.out.println("No completed tasks yet.");
      return;
    }
    printTaskList(history);
  }

  private static void handleUndo() {
    System.out.println("--- Undo Last Action ---");
    try {
      undoManager.undo(taskManager, queueManager, historyManager, taskIndex);
      System.out.println("Last action undone successfully.");
    } catch (NoActionToUndoException | TaskNotFoundException | DuplicateTaskException e) {
      System.out.println("Undo failed: " + e.getMessage());
    }
  }

  private static void handleSortTasks() {
    System.out.println("--- Sort Tasks ---");
    System.out.println("1. By Name   2. By Deadline   3. By Priority");
    int mode = readInt("Choose: ");
    System.out.println();

    // Excludes COMPLETED tasks — sorting is for arranging active work,
    // and a finished task has no ordering relevance here. Mirrors the
    // same filtering handleViewAllTasks() applies for the same reason.
    List<Task> tasks = new ArrayList<>();
    for (Task task : taskManager.getAllTasks()) {
      if (task.getStatus() != Status.COMPLETED) {
        tasks.add(task);
      }
    }
    List<Task> sorted;
    String sortLabel;

    switch (mode) {
      case 1 -> {
        sorted = SortingAlgorithms.mergeSort(tasks, Comparator.comparing(Task::getTitle));
        sortLabel = "Name";
      }
      case 2 -> {
        sorted = SortingAlgorithms.mergeSort(tasks, Comparator.comparing(Task::getDeadline));
        sortLabel = "Deadline";
      }
      case 3 -> {
        sorted = Scheduler.schedule(tasks); // priority + deadline tiebreak
        sortLabel = "Priority";
      }
      default -> {
        System.out.println("Invalid option.");
        return;
      }
    }

    System.out.println("Sorted by " + sortLabel + ":");
    printTaskList(sorted);
  }

  private static void handleSaveTasks() {
    System.out.println("--- Save Tasks ---");
    try {
      storage.saveTasks(taskManager.getAllTasks());
      System.out.println("Tasks saved successfully.");
    } catch (StorageException e) {
      System.out.println("Save failed: " + e.getMessage());
    }
  }

  private static void handleLoadTasks() {
    System.out.println("--- Load Tasks ---");
    try {
      List<Task> loaded = storage.loadTasks();

      // Rebuild TaskManager, the BST index, the pending queue, AND
      // the completed-task history from the loaded data. All four
      // must be reset together here, or a second Load in the same
      // session would duplicate entries in whichever structure was
      // left un-reset.
      taskManager = new TaskManager();
      taskIndex = new BinarySearchTree<>();
      queueManager = new QueueManager();
      historyManager = new HistoryManager();
      statisticsManager = new StatisticsManager(taskManager);

      List<Task> completedTasks = new ArrayList<>();

      for (Task task : loaded) {
        taskManager.addTask(task);
        taskIndex.insert(task);

        // Only tasks that are actually still PENDING belong in the
        // "waiting to be started" queue — a task loaded from disk as
        // already COMPLETED or IN_PROGRESS should not be re-queued.
        if (task.getStatus() == Status.PENDING) {
          queueManager.addToPending(task);
        }

        // Completed tasks belong in history too — collected here and
        // added below, once we can order them correctly (see comment
        // on that loop).
        if (task.getStatus() == Status.COMPLETED) {
          completedTasks.add(task);
        }

        if (task.getId() >= nextTaskId) {
          nextTaskId = task.getId() + 1;
        }
      }

      // HistoryManager.addToHistory() always inserts at the front, so
      // that the most recently completed task is shown first. To
      // reproduce that ordering after a load — regardless of what
      // order tasks happen to appear in the CSV file — we add them
      // here oldest-completed first: each subsequent addToHistory()
      // call then pushes it ahead of the ones already added, leaving
      // the most-recently-completed task at the front once the loop
      // finishes.
      List<Task> byCompletionAscending =
          SortingAlgorithms.mergeSort(completedTasks, Comparator.comparing(Task::getDateCompleted));
      for (Task completed : byCompletionAscending) {
        historyManager.addToHistory(completed);
      }

      System.out.println("Loaded " + loaded.size() + " tasks.");
    } catch (StorageException | DuplicateTaskException e) {
      System.out.println("Load failed: " + e.getMessage());
    }
  }

  private static void handleStatistics() {
    System.out.println(statisticsManager.generateStatistics());
  }

  private static String readLine(String prompt) {
    System.out.print(prompt);
    return scanner.nextLine().trim();
  }

  private static int readInt(String prompt) {
    while (true) {
      System.out.print(prompt);
      String input = scanner.nextLine().trim();
      try {
        return Integer.parseInt(input);
      } catch (NumberFormatException e) {
        System.out.println("Please enter a valid whole number.");
      }
    }
  }

  private static LocalDate readDate(String prompt) {
    while (true) {
      System.out.print(prompt);
      String input = scanner.nextLine().trim();
      try {
        return LocalDate.parse(input);
      } catch (DateTimeParseException e) {
        System.out.println("Please enter a valid date in YYYY-MM-DD format.");
      }
    }
  }

  private static Priority readPriority() {
    while (true) {
      int input = readInt("Priority (1 - HIGH | 2 - MEDIUM | 3 - LOW): ");
      try {
        return Priority.fromLevel(input);
      } catch (IllegalArgumentException e) {
        System.out.println("Please enter 1, 2, or 3.");
      }
    }
  }
}