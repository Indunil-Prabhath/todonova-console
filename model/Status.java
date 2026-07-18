package model;

/**
 * Represents the lifecycle state of a Task.
 * A task moves through these states: PENDING -> IN_PROGRESS -> COMPLETED.
 */
public enum Status {
  PENDING,
  IN_PROGRESS,
  COMPLETED
}