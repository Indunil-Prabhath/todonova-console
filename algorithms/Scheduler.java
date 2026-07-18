package algorithms;

import model.Task;

import java.util.Comparator;
import java.util.List;

/**
 * Implements Priority Scheduling for pending tasks: determines the
 * order in which tasks should be worked on, primarily by Priority
 * (HIGH before MEDIUM before LOW), using Deadline as a tiebreaker
 * for tasks sharing the same priority level (earlier deadlines
 * scheduled first).
 *
 * This is a stateless utility class. It reuses SortingAlgorithms'
 * generic Merge Sort rather than reimplementing sorting logic —
 * scheduling here is expressed as sorting with a specifically
 * constructed multi-key Comparator, not a separate algorithm.
 *
 * Time Complexity: O(n log n), inherited directly from the underlying
 * Merge Sort — constructing the Comparator itself is O(1) and does
 * not add to the asymptotic cost.
 */
public final class Scheduler {

    private Scheduler() {
    }

    /**
     * Produces a new list of tasks ordered by Priority Scheduling
     * policy: Priority ascending (HIGH first), then Deadline ascending
     * (earliest first) as a tiebreaker. The input list is not modified.
     *
     * Compares by Priority.getLevel() explicitly (HIGH=1, MEDIUM=2,
     * LOW=3) rather than relying on the enum's implicit declaration
     * order (ordinal()) — this was a hidden fragility in the original
     * version of this method; the numeric level is now self-documenting
     * at Priority's own declaration and safe even if the enum's
     * constants are ever reordered.
     *
     * @param tasks the tasks to schedule
     * @return a new List of tasks in priority-scheduled order
     */
    public static List<Task> schedule(List<Task> tasks) {
        Comparator<Task> priorityScheduleOrder =
                Comparator.comparingInt((Task t) -> t.getPriority().getLevel())
                        .thenComparing(Task::getDeadline);

        return SortingAlgorithms.mergeSort(tasks, priorityScheduleOrder);
    }
}