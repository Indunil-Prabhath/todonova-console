package exceptions;

/**
 * Thrown when Task data provided (typically from user input) fails
 * validation rules — e.g., blank title, null priority, or a deadline
 * set in the past when that is not permitted.
 */
public class InvalidTaskException extends TaskException {

  public InvalidTaskException(String message) {
    super(message);
  }
}