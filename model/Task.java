package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a single task in the ToDoNova system.
 *
 * A Task is a pure domain object: it knows how to represent itself
 * (its fields, validation rules, and display format) but has no
 * knowledge of how it is stored, sorted, searched, or scheduled.
 * Those responsibilities belong to other layers (manager, algorithms).
 */
public class Task implements Comparable<Task> {

  private final int id;
  private String title;
  private String description;
  private Priority priority;
  private LocalDate deadline;
  private Status status;
  private final LocalDate dateCreated;
  private LocalDate dateStarted;
  private LocalDate dateCompleted;

  /**
   * Constructs a new Task. New tasks always start with status PENDING
   * and no completion date — this is a business rule enforced here,
   * at the single source of truth for what a Task is.
   *
   * @param id          unique identifier for this task
   * @param title       short name of the task (must not be null/blank)
   * @param description detailed explanation of the task
   * @param priority    urgency level (HIGH, MEDIUM, LOW)
   * @param deadline    date by which the task should be completed
   */
  public Task(int id, String title, String description, Priority priority, LocalDate deadline) {
    if (title == null || title.isBlank()) {
      throw new IllegalArgumentException("Task title cannot be null or blank.");
    }
    if (priority == null) {
      throw new IllegalArgumentException("Task priority cannot be null.");
    }

    this.id = id;
    this.title = title;
    this.description = description;
    this.priority = priority;
    this.deadline = deadline;
    this.status = Status.PENDING;
    this.dateCreated = LocalDate.now();
    this.dateStarted = null;
    this.dateCompleted = null;
  }

  public Task(Task other) {
    this.id = other.id;
    this.title = other.title;
    this.description = other.description;
    this.priority = other.priority;
    this.deadline = other.deadline;
    this.status = other.status;
    this.dateCreated = other.dateCreated;
    this.dateStarted = other.dateStarted;
    this.dateCompleted = other.dateCompleted;
  }

  public void restoreFrom(Task snapshot) {
    this.title = snapshot.title;
    this.description = snapshot.description;
    this.priority = snapshot.priority;
    this.deadline = snapshot.deadline;
    this.status = snapshot.status;
    this.dateStarted = snapshot.dateStarted;
    this.dateCompleted = snapshot.dateCompleted;
  }

  public int getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public Priority getPriority() {
    return priority;
  }

  public LocalDate getDeadline() {
    return deadline;
  }

  public Status getStatus() {
    return status;
  }

  public LocalDate getDateCreated() {
    return dateCreated;
  }

  public LocalDate getDateStarted() {
    return dateStarted;
  }

  public LocalDate getDateCompleted() {
    return dateCompleted;
  }

  public void setTitle(String title) {
    if (title == null || title.isBlank()) {
      throw new IllegalArgumentException("Task title cannot be null or blank.");
    }
    this.title = title;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void setPriority(Priority priority) {
    if (priority == null) {
      throw new IllegalArgumentException("Task priority cannot be null.");
    }
    this.priority = priority;
  }

  public void setDeadline(LocalDate deadline) {
    this.deadline = deadline;
  }

  /**
   * Transitions this task from PENDING to IN_PROGRESS and stamps
   * today's date as the start date. Mirrors markCompleted(): a single
   * method rather than separate setStatus()/setDateStarted() calls,
   * keeping the invariant "IN_PROGRESS (or later) implies
   * dateStarted != null" impossible to violate from outside this
   * class.
   */
  public void markStarted() {
    this.status = Status.IN_PROGRESS;
    this.dateStarted = LocalDate.now();
  }

  /**
   * Marks this task as completed and stamps today's date as the
   * completion date. This is intentionally a single method rather
   * than exposing separate setStatus()/setDateCompleted() calls —
   * it keeps the invariant "COMPLETED implies dateCompleted != null"
   * impossible to violate from outside this class.
   */
  public void markCompleted() {
    this.status = Status.COMPLETED;
    this.dateCompleted = LocalDate.now();
  }

  public void setStatus(Status status) {
    if (status == null) {
      throw new IllegalArgumentException("Task status cannot be null.");
    }
    this.status = status;
  }

  /**
   * Restores this task's full lifecycle state (status plus start and
   * completion timestamps) exactly as they were previously recorded.
   *
   * This exists solely for reconstructing a Task from persisted
   * storage, where the original dates must be preserved rather than
   * re-stamped with today's date the way markStarted()/markCompleted()
   * would. It is kept separate from those two methods so their
   * "always stamp today" behavior remains reliable everywhere else.
   *
   * @param status        the status to restore
   * @param dateStarted   the originally recorded start date, or null
   * @param dateCompleted the originally recorded completion date, or null
   */
  public void restoreLifecycle(Status status, LocalDate dateStarted, LocalDate dateCompleted) {
    if (status == null) {
      throw new IllegalArgumentException("Task status cannot be null.");
    }
    this.status = status;
    this.dateStarted = dateStarted;
    this.dateCompleted = dateCompleted;
  }

  private static final int LABEL_WIDTH = 14;

  /**
   * Formats a task's id as a display-friendly code (e.g. id 11 becomes
   * "T011") — a "T" prefix plus the id zero-padded to 3 digits.
   * This is purely a display convention: the underlying id remains a
   * plain int everywhere else (storage, BST ordering, equals/hashCode,
   * user input for lookups), so nothing outside toString() needs to
   * know about it.
   */
  private static String formatTaskId(int id) {
    return "T" + String.format("%03d", id);
  }

  /**
   * Converts an enum constant's name into a readable label, e.g.
   * Priority.HIGH -> "High", Status.IN_PROGRESS -> "In Progress".
   * Splits on underscores and title-cases each resulting word.
   */
  private static String formatEnumLabel(Enum<?> value) {
    String[] words = value.name().split("_");
    StringBuilder result = new StringBuilder();
    for (String word : words) {
      if (result.length() > 0) {
        result.append(' ');
      }
      result.append(word.substring(0, 1)).append(word.substring(1).toLowerCase());
    }
    return result.toString();
  }

  private static void appendField(StringBuilder sb, String label, String value) {
    sb.append(String.format("%-" + LABEL_WIDTH + "s: %s%n", label, value));
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    appendField(sb, "Task ID", formatTaskId(id));
    appendField(sb, "Title", title);
    appendField(sb, "Description", description == null ? "" : description);
    appendField(sb, "Priority", formatEnumLabel(priority));
    appendField(sb, "Deadline", String.valueOf(deadline));
    appendField(sb, "Status", formatEnumLabel(status));
    if (dateStarted != null) {
      appendField(sb, "Started", dateStarted.toString());
    }
    if (dateCompleted != null) {
      appendField(sb, "Completed", dateCompleted.toString());
    }
    // Trim the trailing line separator left by the last appendField call,
    // so callers that print this with println() don't get a blank line.
    sb.setLength(sb.length() - System.lineSeparator().length());
    return sb.toString();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (!(o instanceof Task))
      return false;
    Task task = (Task) o;
    return id == task.id;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  /**
   * Defines the natural ordering of Task objects, by id.
   * This ordering is what the BinarySearchTree relies on to decide
   * whether a given Task belongs in a node's left or right subtree.
   *
   * @param other the Task to compare against
   * @return negative if this task's id is smaller, positive if larger,
   *         zero if equal
   */
  @Override
  public int compareTo(Task other) {
    return Integer.compare(this.id, other.id);
  }
}