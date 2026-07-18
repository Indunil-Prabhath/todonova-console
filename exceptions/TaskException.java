package exceptions;

/**
 * Base class for all checked exceptions specific to ToDoNova's task
 * domain. Having a common superclass allows calling code to catch
 * any ToDoNova-related failure generically, while still permitting
 * specific catch blocks for individual exception types when needed.
 *
 * This is intentionally abstract — client code should never throw a
 * raw TaskException, only one of its specific subclasses, so that
 * the error always carries precise meaning.
 */
public abstract class TaskException extends Exception {

  protected TaskException(String message) {
    super(message);
  }
}