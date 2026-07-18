package model;

/**
 * Represents the kind of reversible action recorded for Undo purposes.
 */
public enum ActionType {
  DELETE,
  UPDATE,
  COMPLETE,
  START
}