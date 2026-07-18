package algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Provides a generic Merge Sort implementation operating on List-based
 * collections, ordered by a caller-supplied Comparator.
 *
 * This is a stateless utility class — all methods are static. Using
 * Comparator (rather than requiring T to implement Comparable) allows
 * the same sort algorithm to order Task objects by name, deadline, or
 * priority interchangeably, without Task being locked into a single
 * fixed ordering.
 *
 * Time Complexity: O(n log n) in all cases (best, average, worst) —
 * Merge Sort's performance does not depend on the input's initial
 * order, unlike Quick Sort.
 * Space Complexity: O(n) — auxiliary lists are used during merging;
 * this is not an in-place sort.
 */
public final class SortingAlgorithms {

  private SortingAlgorithms() {
  }

  /**
   * Sorts a list using Merge Sort according to the given Comparator,
   * returning a new sorted list. The original list is not modified.
   *
   * @param list       the list to sort
   * @param comparator defines the ordering to sort by
   * @param <T>        the element type
   * @return a new List containing all elements in sorted order
   */
  public static <T> List<T> mergeSort(List<T> list, Comparator<T> comparator) {
    // Base case: a list of size 0 or 1 is trivially already sorted.
    if (list.size() <= 1) {
      return new ArrayList<>(list);
    }

    // Divide: split into two halves.
    int mid = list.size() / 2;
    List<T> left = new ArrayList<>(list.subList(0, mid));
    List<T> right = new ArrayList<>(list.subList(mid, list.size()));

    // Conquer: recursively sort each half.
    List<T> sortedLeft = mergeSort(left, comparator);
    List<T> sortedRight = mergeSort(right, comparator);

    // Combine: merge the two sorted halves into one sorted list.
    return merge(sortedLeft, sortedRight, comparator);
  }

  /**
   * Merges two already-sorted lists into a single sorted list.
   * This is the "combine" step of Merge Sort, and the only place
   * actual comparisons happen.
   *
   * Time Complexity: O(n) where n is the combined size of both
   * lists — each element is compared and placed exactly once.
   *
   * Stability note: when elements compare as equal, we always take
   * from 'left' first (see the <= 0 check below). Since 'left'
   * consists of elements that appeared earlier in the original list
   * than 'right', this preserves their original relative order —
   * this is precisely what makes Merge Sort a STABLE sort.
   */
  private static <T> List<T> merge(List<T> left, List<T> right, Comparator<T> comparator) {
    List<T> merged = new ArrayList<>(left.size() + right.size());
    int i = 0; // pointer into left
    int j = 0; // pointer into right

    while (i < left.size() && j < right.size()) {
      if (comparator.compare(left.get(i), right.get(j)) <= 0) {
        merged.add(left.get(i));
        i++;
      } else {
        merged.add(right.get(j));
        j++;
      }
    }

    // At most one of the following two loops will actually execute
    // any iterations — one side may be fully consumed already, but
    // the other side's remaining elements are already sorted, so
    // we can simply append them as-is.
    while (i < left.size()) {
      merged.add(left.get(i));
      i++;
    }
    while (j < right.size()) {
      merged.add(right.get(j));
      j++;
    }

    return merged;
  }
}