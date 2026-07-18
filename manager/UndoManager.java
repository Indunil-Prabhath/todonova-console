package manager;

import datastructures.BinarySearchTree;
import datastructures.CustomStack;
import model.ActionType;
import model.Status;
import model.Task;
import exceptions.NoActionToUndoException;
import exceptions.TaskNotFoundException;
import exceptions.DuplicateTaskException;

/**
 * Manages the Undo history for task actions (Delete, Update, Complete),
 * using a CustomStack<UndoableAction> to guarantee that the most
 * recently performed action is always the first one reversed (LIFO).
 *
 * This class implements the "receiver-side" coordination of the
 * Command Pattern: it knows HOW to reverse each ActionType against a
 * TaskManager, given a recorded UndoableAction.
 */
public class UndoManager {

  private final CustomStack<UndoableAction> undoStack;

  public UndoManager() {
    this.undoStack = new CustomStack<>();
  }

  /**
   * Records that a task was deleted, storing a snapshot of the task
   * as it existed at the moment of deletion (so it can be fully
   * re-inserted later if undone).
   *
   * @param deletedTask the task that was just removed from TaskManager
   */
  public void recordDelete(Task deletedTask) {
    undoStack.push(new UndoableAction(ActionType.DELETE, new Task(deletedTask)));
  }

  /**
   * Records that a task is about to be updated, storing a snapshot
   * of its state BEFORE the update is applied.
   *
   * IMPORTANT: this must be called with the task's state captured
   * BEFORE mutation, not after — otherwise the snapshot would be
   * identical to the already-updated state, making undo meaningless.
   *
   * @param taskBeforeUpdate the task's state prior to the update
   */
  public void recordUpdate(Task taskBeforeUpdate) {
    undoStack.push(new UndoableAction(ActionType.UPDATE, new Task(taskBeforeUpdate)));
  }

  /**
   * Records that a task is about to be marked completed, storing a
   * snapshot of its state BEFORE completion (same "capture before
   * mutation" requirement as recordUpdate).
   *
   * @param taskBeforeCompletion the task's state prior to completion
   */
  public void recordCompletion(Task taskBeforeCompletion) {
    undoStack.push(new UndoableAction(ActionType.COMPLETE, new Task(taskBeforeCompletion)));
  }

  /**
   * Records that a task is about to be marked IN_PROGRESS (started),
   * storing a snapshot of its state BEFORE the transition (same
   * "capture before mutation" requirement as recordUpdate/
   * recordCompletion).
   *
   * @param taskBeforeStart the task's state prior to being started
   */
  public void recordStart(Task taskBeforeStart) {
    undoStack.push(new UndoableAction(ActionType.START, new Task(taskBeforeStart)));
  }

  /**
   * Reverses the most recently recorded action, fully restoring every
   * structure that action originally affected — not just TaskManager.
   *
   * This method now coordinates across TaskManager, QueueManager,
   * HistoryManager, and the BST index. This is a deliberate widening
   * of UndoManager's responsibilities: undo must be able to reverse
   * an action completely, and a completed/deleted task's effects are
   * not confined to TaskManager alone, so UndoManager needs visibility
   * into every structure a reversible action can touch.
   *
   * Time Complexity: O(1) for the stack pop itself; the reversal work
   * is dominated by whichever underlying operations each case
   * requires (TaskManager add/delete are O(n)/O(1) as documented on
   * those methods, HistoryManager.removeFromHistory O(n) as documented above).
   *
   * @param taskManager    the TaskManager to apply the reversal against
   * @param queueManager   the pending queue to keep in sync
   * @param historyManager the completed-task history to keep in sync
   * @param taskIndex      the BST index to keep in sync
   * @throws NoActionToUndoException if there is nothing to undo
   * @throws TaskNotFoundException   if the task being restored no
   *                                 longer exists (e.g., was
   *                                 permanently removed by other
   *                                 means since the action)
   * @throws DuplicateTaskException  if restoring a deleted task
   *                                 would collide with an existing
   *                                 task ID (should not normally
   *                                 happen, but defended against)
   */
  public void undo(TaskManager taskManager, QueueManager queueManager,
                    HistoryManager historyManager, BinarySearchTree<Task> taskIndex)
      throws NoActionToUndoException, TaskNotFoundException, DuplicateTaskException {

    if (undoStack.isEmpty()) {
      throw new NoActionToUndoException();
    }

    UndoableAction action = undoStack.pop();
    Task snapshot = action.getSnapshot();

    switch (action.getType()) {
      case DELETE:
        // The task no longer exists anywhere; re-insert it into every
        // structure it originally belonged to, based on the status it
        // held at the moment it was deleted.
        Task restored = new Task(snapshot);
        taskManager.addTask(restored);
        taskIndex.insert(restored);
        if (restored.getStatus() == Status.PENDING) {
          queueManager.addToPending(restored);
        } else if (restored.getStatus() == Status.COMPLETED) {
          // Mirrors handleDeleteTask()'s removeFromHistory() in
          // reverse: a task that was COMPLETED (and therefore in
          // history) at the time it was deleted belongs back in
          // history once that deletion is undone.
          historyManager.addToHistory(restored);
        }
        break;

      case UPDATE:
        // The task still exists (only its fields changed); restore
        // them. Update never touches the queue, history, or BST
        // membership (the id — the BST's ordering key — never
        // changes during an update), so no further coordination
        // is needed here.
        Task taskToRevert = taskManager.getTask(snapshot.getId());
        taskToRevert.restoreFrom(snapshot);
        break;

      case COMPLETE:
        // The task still exists in TaskManager; restore its
        // pre-completion fields, THEN remove it from history (it is
        // no longer "completed"), and re-queue it if it was pending
        // before completion — mirroring exactly what handleCompleteTask
        // did on the way in, in reverse.
        Task taskToUncomplete = taskManager.getTask(snapshot.getId());
        taskToUncomplete.restoreFrom(snapshot);
        historyManager.removeFromHistory(taskToUncomplete.getId());
        if (taskToUncomplete.getStatus() == Status.PENDING) {
          queueManager.addToPending(taskToUncomplete);
        }
        break;

      case START:
        // The task still exists in TaskManager; restore its
        // pre-start status (always PENDING, since only PENDING tasks
        // can be started), and re-queue it — mirroring exactly what
        // handleStartTask did on the way in, in reverse.
        Task taskToUnstart = taskManager.getTask(snapshot.getId());
        taskToUnstart.restoreFrom(snapshot);
        queueManager.addToPending(taskToUnstart);
        break;
    }
  }

  public boolean hasUndoableAction() {
    return !undoStack.isEmpty();
  }

  public int size() {
    return undoStack.size();
  }
}