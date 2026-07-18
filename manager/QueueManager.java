package manager;

import datastructures.CustomQueue;
import model.Task;
import exceptions.TaskNotFoundException;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the pending task queue: tasks that are waiting to be
 * started, processed in FIFO order (oldest-added task is worked on
 * first).
 *
 * This class is a thin domain-specific wrapper around CustomQueue<Task>,
 * translating generic queue operations into task-scheduling vocabulary,
 * and translating CustomQueue's generic runtime exceptions into
 * ToDoNova's own checked exception types.
 */
public class QueueManager {

  private final CustomQueue<Task> pendingQueue;

  public QueueManager() {
    this.pendingQueue = new CustomQueue<>();
  }

  /**
   * Adds a task to the back of the pending queue.
   * Time Complexity: O(1), inherited from CustomQueue.enqueue().
   *
   * @param task the task to add to the pending queue
   */
  public void addToPending(Task task) {
    pendingQueue.enqueue(task);
  }

  /**
   * Removes and returns the next task to be worked on (the one that
   * has been pending the longest).
   * Time Complexity: O(1), inherited from CustomQueue.dequeue().
   *
   * @return the next task in FIFO order
   * @throws TaskNotFoundException if the pending queue is empty
   */
  public Task getNextTask() throws TaskNotFoundException {
    if (pendingQueue.isEmpty()) {
      throw new TaskNotFoundException("The pending queue is empty — no tasks to retrieve.");
    }
    return pendingQueue.dequeue();
  }

  /**
   * Returns a snapshot list of all pending tasks, in FIFO order
   * (front of the queue first), without removing them. Useful for
   * displaying the queue's contents to the user (menu option
   * "View Pending Queue").
   *
   * Time Complexity: O(n) — must dequeue and re-enqueue every
   * element to inspect the queue without permanently consuming it,
   * since CustomQueue exposes no non-destructive traversal.
   *
   * @return a List snapshot of pending tasks, oldest first
   */
  public List<Task> viewPendingQueue() {
    List<Task> snapshot = new ArrayList<>();
    int count = pendingQueue.size();

    // Drain the queue into the snapshot list, then rebuild it by
    // re-enqueueing the same tasks in the same order — this
    // preserves FIFO order and leaves the queue's actual contents
    // unchanged from the caller's perspective.
    for (int i = 0; i < count; i++) {
      Task task = pendingQueue.dequeue();
      snapshot.add(task);
      pendingQueue.enqueue(task);
    }

    return snapshot;
  }

  public boolean isEmpty() {
    return pendingQueue.isEmpty();
  }

  public int size() {
    return pendingQueue.size();
  }
}