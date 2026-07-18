package exceptions;

/**
 * Thrown when a save or load operation against task storage fails
 * (e.g., file I/O error, corrupted/unreadable data format).
 *
 * Wraps the underlying low-level cause (typically an IOException)
 * so callers can catch a single, domain-meaningful exception type
 * instead of depending directly on java.io exception types.
 */
public class StorageException extends TaskException {

  public StorageException(String message, Throwable cause) {
    super(message);
    initCause(cause);
  }

  public StorageException(String message) {
    super(message);
  }
}