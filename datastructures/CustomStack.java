package datastructures;

/**
 * A generic, singly-linked-node-backed Stack implementation providing
 * LIFO (Last-In, First-Out) semantics.
 *
 * Built from scratch (rather than using java.util.Stack or ArrayDeque)
 * to demonstrate pointer-based data structure mechanics. This class
 * has no knowledge of Task or any ToDoNova domain object — it is a
 * fully generic, reusable container.
 *
 * All operations (push, pop, peek, isEmpty, size) run in O(1) time,
 * since we always operate on the "top" node directly, with no
 * traversal or resizing required.
 *
 * @param <T> the type of elements held in this stack
 */
public class CustomStack<T> {

  private StackNode<T> top;
  private int size;

  public CustomStack() {
    this.top = null;
    this.size = 0;
  }

  /**
   * Pushes a new item onto the top of the stack.
   * Time Complexity: O(1) — we create one node and relink one pointer.
   *
   * @param item the item to push
   */
  public void push(T item) {
    StackNode<T> newNode = new StackNode<>(item);
    newNode.next = top;
    top = newNode;
    size++;
  }

  /**
   * Removes and returns the item at the top of the stack.
   * Time Complexity: O(1).
   *
   * @return the top item
   * @throws IllegalStateException if the stack is empty
   */
  public T pop() {
    if (isEmpty()) {
      throw new IllegalStateException("Cannot pop from an empty stack.");
    }
    T data = top.data;
    top = top.next;
    size--;
    return data;
  }

  /**
   * Returns (without removing) the item at the top of the stack.
   * Time Complexity: O(1).
   *
   * @return the top item
   * @throws IllegalStateException if the stack is empty
   */
  public T peek() {
    if (isEmpty()) {
      throw new IllegalStateException("Cannot peek an empty stack.");
    }
    return top.data;
  }

  /**
   * @return true if the stack has no elements
   */
  public boolean isEmpty() {
    return top == null;
  }

  /**
   * @return the number of elements currently in the stack
   */
  public int size() {
    return size;
  }
}