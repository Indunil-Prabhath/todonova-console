package manager;

/**
 * An immutable snapshot of aggregate task statistics at the moment it
 * was computed by StatisticsManager. Purely a data-holder — it has no
 * behavior of its own beyond exposing its computed values.
 */
public final class TaskStatistics {

  private final int totalTasks;
  private final int completedTasks;
  private final int pendingTasks;
  private final int inProgressTasks;
  private final int highPriorityTasks;
  private final int mediumPriorityTasks;
  private final int lowPriorityTasks;

  public TaskStatistics(int totalTasks, int completedTasks, int pendingTasks,
      int inProgressTasks, int highPriorityTasks,
      int mediumPriorityTasks, int lowPriorityTasks) {
    this.totalTasks = totalTasks;
    this.completedTasks = completedTasks;
    this.pendingTasks = pendingTasks;
    this.inProgressTasks = inProgressTasks;
    this.highPriorityTasks = highPriorityTasks;
    this.mediumPriorityTasks = mediumPriorityTasks;
    this.lowPriorityTasks = lowPriorityTasks;
  }

  public int getTotalTasks() {
    return totalTasks;
  }

  public int getCompletedTasks() {
    return completedTasks;
  }

  public int getPendingTasks() {
    return pendingTasks;
  }

  public int getInProgressTasks() {
    return inProgressTasks;
  }

  public int getHighPriorityTasks() {
    return highPriorityTasks;
  }

  public int getMediumPriorityTasks() {
    return mediumPriorityTasks;
  }

  public int getLowPriorityTasks() {
    return lowPriorityTasks;
  }

  @Override
  public String toString() {
    return String.format(
        """
            ---- Task Statistics ----
            Total Tasks:        %d
            Completed:          %d
            Pending:            %d
            In Progress:        %d
            High Priority:      %d
            Medium Priority:    %d
            Low Priority:       %d
            --------------------------""",
        totalTasks, completedTasks, pendingTasks, inProgressTasks,
        highPriorityTasks, mediumPriorityTasks, lowPriorityTasks);
  }
}