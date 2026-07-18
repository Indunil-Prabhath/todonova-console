package exceptions;

/**
 * Thrown when the user requests an Undo but no undoable actions have
 * been recorded (the undo history is empty).
 */
public class NoActionToUndoException extends TaskException {

  public NoActionToUndoException() {
    super("There is no action to undo.");
  }
}