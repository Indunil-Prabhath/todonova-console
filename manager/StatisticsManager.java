package manager;

import model.Task;

import java.util.List;

/**
 * Computes aggregate statistics over the current set of active tasks.
 *
 * StatisticsManager holds no state of its own — every call to
 * generateStatistics() recomputes fresh counts by traversing the
 * current task list from TaskManager, guaranteeing the reported
 * numbers always reflect reality with no risk of stale/desynced
 * counters.
 *
 * Time Complexity: O(n), a single pass over all active tasks,
 * computing every statistic simultaneously in that one traversal.
 */
public class StatisticsManager {

  private final TaskManager taskManager;

  public StatisticsManager(TaskManager taskManager) {
    this.taskManager = taskManager;
  }

  /**
   * Computes and returns a fresh TaskStatistics snapshot based on
   * the current state of the active task list.
   *
   * @return a TaskStatistics object with all counts computed
   */
  public TaskStatistics generateStatistics() {
    List<Task> tasks = taskManager.getAllTasks();

    int completed = 0;
    int pending = 0;
    int inProgress = 0;
    int high = 0;
    int medium = 0;
    int low = 0;

    for (Task task : tasks) {
      switch (task.getStatus()) {
        case COMPLETED -> completed++;
        case PENDING -> pending++;
        case IN_PROGRESS -> inProgress++;
      }

      switch (task.getPriority()) {
        case HIGH -> high++;
        case MEDIUM -> medium++;
        case LOW -> low++;
      }
    }

    return new TaskStatistics(
        tasks.size(), completed, pending, inProgress, high, medium, low);
  }
}