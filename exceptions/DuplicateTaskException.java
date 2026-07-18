package exceptions;

/**
 * Thrown when attempting to add a Task whose ID already exists in
 * the system. Task IDs must be unique — this exception enforces
 * that business rule at the point of insertion.
 */
public class DuplicateTaskException extends TaskException {

  public DuplicateTaskException(int taskId) {
    super("A task with ID " + taskId + " already exists.");
  }
}