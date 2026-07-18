package manager;

import model.Status;
import model.Task;
import exceptions.DuplicateTaskException;
import exceptions.TaskNotFoundException;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the collection of active (not-yet-archived) tasks in the
 * system, backed by an ArrayList.
 *
 * Responsibilities:
 * - Add, update, delete, and retrieve tasks
 * - Enforce uniqueness of Task IDs
 * - Provide read-only access to the full task list for other layers
 * (algorithms, statistics, storage) to consume
 *
 * TaskManager deliberately does NOT sort, search by algorithm, persist
 * to disk, or manage undo history — those responsibilities belong to
 * other classes (SortingAlgorithms, SearchAlgorithms, FileManager,
 * UndoManager), keeping this class focused on one job: owning and
 * mutating the active task collection.
 */
public class TaskManager {

  private final List<Task> tasks;

  public TaskManager() {
    this.tasks = new ArrayList<>();
  }

  /**
   * Adds a new task to the active task list.
   *
   * @param task the task to add
   * @throws DuplicateTaskException if a task with the same ID already exists
   */
  public void addTask(Task task) throws DuplicateTaskException {
    if (findById(task.getId()) != null) {
      throw new DuplicateTaskException(task.getId());
    }
    tasks.add(task);
  }

  /**
   * Removes a task from the active list by ID.
   *
   * @param id the ID of the task to remove
   * @return the removed Task (useful for Undo functionality later)
   * @throws TaskNotFoundException if no task with the given ID exists
   */
  public Task deleteTask(int id) throws TaskNotFoundException {
    Task task = findById(id);
    if (task == null) {
      throw new TaskNotFoundException(id);
    }
    tasks.remove(task);
    return task;
  }

  /**
   * Retrieves a task by ID.
   *
   * @param id the task ID to search for
   * @return the matching Task
   * @throws TaskNotFoundException if no task with the given ID exists
   */
  public Task getTask(int id) throws TaskNotFoundException {
    Task task = findById(id);
    if (task == null) {
      throw new TaskNotFoundException(id);
    }
    return task;
  }

  /**
   * Returns a defensive copy of all active tasks.
   *
   * A copy (rather than the internal list itself) is returned so that
   * callers cannot bypass TaskManager's methods to mutate the
   * underlying collection directly — preserving encapsulation.
   *
   * @return a new List containing all active tasks
   */
  public List<Task> getAllTasks() {
    return new ArrayList<>(tasks);
  }

  /**
   * Returns a defensive copy of all active tasks whose status matches
   * the given status — e.g. all currently IN_PROGRESS tasks.
   *
   * This is a simple O(n) linear scan filter over the active task
   * list, applied here as a status-equality filter rather than an
   * ID/name lookup. It lives on TaskManager, not in Main.java or a
   * separate algorithm class, because "which tasks currently have
   * this status" is a query directly over the collection TaskManager
   * already owns — keeping it here avoids leaking business logic
   * into the orchestration layer.
   *
   * @param status the status to filter by
   * @return a new List containing only tasks with a matching status
   */
  public List<Task> getTasksByStatus(Status status) {
    List<Task> result = new ArrayList<>();
    for (Task task : tasks) {
      if (task.getStatus() == status) {
        result.add(task);
      }
    }
    return result;
  }

  /**
   * @return the number of active tasks currently managed
   */
  public int size() {
    return tasks.size();
  }

  /**
   * Internal linear scan helper used by add/delete/get operations.
   * TaskManager needs this private lookup for its own invariant
   * checks (like duplicate-ID detection) regardless of which search
   * algorithm the public search feature exposes from the menu.
   *
   * @param id task ID to find
   * @return the matching Task, or null if not found
   */
  private Task findById(int id) {
    for (Task task : tasks) {
      if (task.getId() == id) {
        return task;
      }
    }
    return null;
  }
}