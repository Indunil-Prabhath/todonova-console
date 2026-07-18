package manager;

import model.ActionType;
import model.Task;

/**
 * Represents a single reversible action, pairing an ActionType with a
 * snapshot of the affected Task's state immediately BEFORE the action
 * occurred.
 *
 * This class implements the Command Pattern's "command object" concept:
 * rather than an action's details being lost immediately after
 * execution, it is packaged into an object that UndoManager can later
 * use to reverse the action.
 *
 * Immutable by design — once created, an UndoableAction's contents
 * never change, since it represents a historical fact ("this action
 * happened, here is what preceded it") that should not be alterable.
 */
public final class UndoableAction {

  private final ActionType type;
  private final Task snapshot;

  /**
   * @param type     the kind of action being recorded
   * @param snapshot an independent COPY of the task's state before
   *                 the action was applied (must be a copy, not a
   *                 live reference — see Task's copy constructor)
   */
  public UndoableAction(ActionType type, Task snapshot) {
    this.type = type;
    this.snapshot = snapshot;
  }

  public ActionType getType() {
    return type;
  }

  public Task getSnapshot() {
    return snapshot;
  }
}