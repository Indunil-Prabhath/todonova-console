package model;

/**
 * Represents the urgency level of a Task.
 * Using an enum guarantees that a Task's priority can only ever be
 * one of these three fixed values — invalid priorities are impossible
 * to represent, which eliminates an entire class of bugs at compile time.
 *
 * Each constant carries an explicit numeric level (HIGH=1, MEDIUM=2,
 * LOW=3), rather than relying on the enum's implicit declaration-order
 * ordinal(). This makes "what does HIGH rank as?" self-documenting at
 * the point of declaration, and immune to breaking silently if the
 * enum's constants are ever reordered — a hidden fragility this
 * project previously had (see Scheduler.java's use of this level).
 */
public enum Priority {
  HIGH(1),
  MEDIUM(2),
  LOW(3);

  private final int level;

  Priority(int level) {
    this.level = level;
  }

  /**
   * @return this priority's explicit numeric level (lower number =
   *         more urgent: HIGH=1, MEDIUM=2, LOW=3)
   */
  public int getLevel() {
    return level;
  }

  /**
   * Returns the Priority constant matching the given numeric level.
   * This is the inverse of getLevel() — it lets calling code (e.g.
   * console menu input) accept a plain number and convert it back to
   * a type-safe Priority constant, the same way Java's built-in
   * valueOf(String) converts a name back to a constant.
   *
   * @param level the numeric level to look up (1, 2, or 3)
   * @return the matching Priority constant
   * @throws IllegalArgumentException if no Priority has that level
   */
  public static Priority fromLevel(int level) {
    for (Priority priority : values()) {
      if (priority.level == level) {
        return priority;
      }
    }
    throw new IllegalArgumentException("No Priority with level: " + level);
  }
}