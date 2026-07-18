package manager;

import datastructures.CustomLinkedList;
import model.Task;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the history of completed tasks, backed by a CustomLinkedList.
 *
 * Newly completed tasks are added to the FRONT of the list (addFirst),
 * so that when history is displayed, the most recently completed task
 * appears first — a deliberate UX decision, since users generally care
 * most about recent activity.
 *
 * This class is a thin domain-specific wrapper around
 * CustomLinkedList<Task>, translating generic list operations into
 * history-tracking vocabulary.
 */
public class HistoryManager {

  private final CustomLinkedList<Task> history;

  public HistoryManager() {
    this.history = new CustomLinkedList<>();
  }

  /**
   * Records a task as completed, adding it to the front of the
   * history list (most recent first).
   * Time Complexity: O(1), inherited from CustomLinkedList.addFirst().
   *
   * @param task the completed task to archive
   */
  public void addToHistory(Task task) {
    history.addFirst(task);
  }

  /**
   * Returns a snapshot list of the full completed-task history,
   * ordered most-recently-completed first.
   *
   * Time Complexity: O(n) — uses CustomLinkedList.toArray(), which
   * must traverse every node once.
   *
   * @return a List of completed tasks, most recent first
   */

  public List<Task> getHistory() {
    Object[] snapshot = history.toArray();
    List<Task> result = new ArrayList<>();
    for (Object item : snapshot) {
      result.add((Task) item);
    }
    return result;
  }

  public int size() {
    return history.size();
  }

  public boolean isEmpty() {
    return history.isEmpty();
  }

  /**
   * Removes a task from history by ID, if present. Necessary because
   * CustomLinkedList is a generic, domain-agnostic structure with no
   * built-in "find and remove by task ID" operation — that
   * domain-aware lookup belongs here, in the manager layer, not in
   * the generic data structure itself.
   *
   * Time Complexity: O(n) — must scan to locate the matching task,
   * then remove it by index.
   *
   * @param taskId the ID of the task to remove from history
   * @return true if a matching task was found and removed, false
   *         if no task with that ID was present in history
   */
  public boolean removeFromHistory(int taskId) {
    Object[] snapshot = history.toArray();
    for (int i = 0; i < snapshot.length; i++) {
      Task current = (Task) snapshot[i];
      if (current.getId() == taskId) {
        history.remove(i);
        return true;
      }
    }
    return false;
  }
}