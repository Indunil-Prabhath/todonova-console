package datastructures;

/**
 * A generic, singly-linked-node-backed List implementation supporting
 * insertion and removal at the front, back, or an arbitrary index, as
 * well as full traversal.
 *
 * Built from scratch to demonstrate general-purpose linked list
 * mechanics — in contrast to CustomStack and CustomQueue, which are
 * structurally similar internally but deliberately expose a narrow,
 * restricted API. This class exposes the "full" set of operations.
 *
 * This class has no knowledge of Task or any ToDoNova domain object —
 * it is a fully generic, reusable container, intended in this project
 * to back the Completed Task History feature.
 *
 * @param <T> the type of elements held in this list
 */
public class CustomLinkedList<T> {

  private ListNode<T> head;
  private ListNode<T> tail;
  private int size;

  public CustomLinkedList() {
    this.head = null;
    this.tail = null;
    this.size = 0;
  }

  /**
   * Inserts a new item at the beginning of the list.
   * Time Complexity: O(1).
   *
   * @param item the item to insert
   */
  public void addFirst(T item) {
    ListNode<T> newNode = new ListNode<>(item);
    if (isEmpty()) {
      head = newNode;
      tail = newNode;
    } else {
      newNode.next = head;
      head = newNode;
    }
    size++;
  }

  /**
   * Inserts a new item at the end of the list.
   * Time Complexity: O(1) — thanks to maintaining a direct tail
   * reference, no traversal is needed.
   *
   * @param item the item to insert
   */
  public void addLast(T item) {
    ListNode<T> newNode = new ListNode<>(item);
    if (isEmpty()) {
      head = newNode;
      tail = newNode;
    } else {
      tail.next = newNode;
      tail = newNode;
    }
    size++;
  }

  /**
   * Retrieves the item at the given index.
   * Time Complexity: O(n) — a singly-linked list has no random
   * access; we must walk from head, one node at a time, until we
   * reach the target index.
   *
   * @param index zero-based position to retrieve
   * @return the item at that index
   * @throws IndexOutOfBoundsException if index is out of range
   */
  public T get(int index) {
    ListNode<T> node = getNodeAt(index);
    return node.data;
  }

  /**
   * Removes and returns the item at the given index.
   * Time Complexity: O(n) — requires traversing to (index - 1) to
   * relink the pointer around the removed node.
   *
   * @param index zero-based position to remove
   * @return the removed item
   * @throws IndexOutOfBoundsException if index is out of range
   */
  public T remove(int index) {
    validateIndex(index);

    if (index == 0) {
      T data = head.data;
      head = head.next;
      if (head == null) {
        tail = null; // list became empty
      }
      size--;
      return data;
    }

    ListNode<T> previous = getNodeAt(index - 1);
    ListNode<T> target = previous.next;
    previous.next = target.next;

    if (target == tail) {
      tail = previous; // we removed the last node
    }
    size--;
    return target.data;
  }

  /**
   * @return true if the list has no elements
   */
  public boolean isEmpty() {
    return head == null;
  }

  /**
   * @return the number of elements currently in the list
   */
  public int size() {
    return size;
  }

  /**
   * Internal traversal helper: walks from head to the given index.
   * Time Complexity: O(n).
   *
   * @param index zero-based position to reach
   * @return the node at that index
   */
  private ListNode<T> getNodeAt(int index) {
    validateIndex(index);
    ListNode<T> current = head;
    for (int i = 0; i < index; i++) {
      current = current.next;
    }
    return current;
  }

  private void validateIndex(int index) {
    if (index < 0 || index >= size) {
      throw new IndexOutOfBoundsException(
          "Index " + index + " is out of bounds for size " + size);
    }
  }

  /**
   * Produces a simple array snapshot of the list's contents, in
   * order from head to tail. Useful for callers (e.g.,
   * HistoryManager) that want to display or further process all
   * elements without exposing the internal node structure.
   *
   * Time Complexity: O(n).
   *
   * @return an Object array containing all elements in order
   */
  public Object[] toArray() {
    Object[] result = new Object[size];
    ListNode<T> current = head;
    int i = 0;
    while (current != null) {
      result[i++] = current.data;
      current = current.next;
    }
    return result;
  }
}