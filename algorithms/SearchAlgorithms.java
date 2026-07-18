package algorithms;

import java.util.List;

/**
 * Provides a generic Binary Search algorithm operating on
 * List-based collections.
 *
 * This is a stateless utility class — all methods are static, since
 * searching is a pure operation on input data with no need for
 * instance state. Kept fully generic and decoupled from the Task
 * domain so this algorithm remains reusable across any list of
 * comparable elements.
 */
public final class SearchAlgorithms {

  // Private constructor prevents instantiation of this utility class.
  private SearchAlgorithms() {
  }

  /**
   * Performs a Binary Search on a list that MUST already be sorted
   * in ascending order according to natural ordering (Comparable).
   * Passing an unsorted list produces undefined, unreliable results
   * — the algorithm has no way to detect that its precondition was
   * violated.
   *
   * Time Complexity:
   * Best case: O(1) — target is the middle element
   * Average case: O(log n) — search space halves each comparison
   * Worst case: O(log n) — target at an extreme, or absent
   *
   * @param sortedList a list already sorted in ascending order
   * @param target     the value to find
   * @param <T>        the element type, must be Comparable
   * @return the index of the matching element, or -1 if not found
   */
  public static <T extends Comparable<T>> int binarySearch(List<T> sortedList, T target) {
    int low = 0;
    int high = sortedList.size() - 1;

    while (low <= high) {
      int mid = low + (high - low) / 2; // avoids potential int overflow vs (low+high)/2
      int comparison = target.compareTo(sortedList.get(mid));

      if (comparison == 0) {
        return mid;
      } else if (comparison < 0) {
        high = mid - 1; // target is smaller: discard right half
      } else {
        low = mid + 1; // target is larger: discard left half
      }
    }

    return -1; // low > high means the search space is exhausted
  }
}