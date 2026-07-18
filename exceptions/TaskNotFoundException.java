package exceptions;

/**
 * Thrown when an operation references a Task ID that does not exist
 * in the system (e.g., searching, updating, deleting, or completing
 * a task that isn't present).
 */
public class TaskNotFoundException extends TaskException {

  public TaskNotFoundException(int taskId) {
    super("No task found with ID: " + taskId);
  }

  public TaskNotFoundException(String message) {
    super(message);
  }
}