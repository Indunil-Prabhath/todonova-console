package datastructures;

/**
 * A generic, singly-linked-node-backed Queue implementation providing
 * FIFO (First-In, First-Out) semantics.
 *
 * Built from scratch (rather than using java.util.LinkedList or
 * ArrayDeque) to demonstrate pointer-based data structure mechanics.
 * Maintains explicit front and rear references so that both enqueue
 * and dequeue run in O(1) time, avoiding the O(n) traversal that a
 * single-pointer implementation would require for enqueue.
 *
 * This class has no knowledge of Task or any ToDoNova domain object —
 * it is a fully generic, reusable container.
 *
 * @param <T> the type of elements held in this queue
 */
public class CustomQueue<T> {

  private QueueNode<T> front;
  private QueueNode<T> rear;
  private int size;

  public CustomQueue() {
    this.front = null;
    this.rear = null;
    this.size = 0;
  }

  /**
   * Adds a new item to the back of the queue.
   * Time Complexity: O(1) — thanks to maintaining a direct rear
   * reference, no traversal is needed to find the insertion point.
   *
   * @param item the item to enqueue
   */
  public void enqueue(T item) {
    QueueNode<T> newNode = new QueueNode<>(item);

    if (isEmpty()) {
      // Special case: queue was empty, so this single node is
      // both the front and the rear.
      front = newNode;
      rear = newNode;
    } else {
      rear.next = newNode;
      rear = newNode;
    }
    size++;
  }

  /**
   * Removes and returns the item at the front of the queue.
   * Time Complexity: O(1).
   *
   * @return the front item
   * @throws IllegalStateException if the queue is empty
   */
  public T dequeue() {
    if (isEmpty()) {
      throw new IllegalStateException("Cannot dequeue from an empty queue.");
    }
    T data = front.data;
    front = front.next;

    if (front == null) {
      // Special case: we just removed the last remaining node,
      // so rear must be reset too, otherwise it would dangle,
      // pointing at a node no longer reachable from front.
      rear = null;
    }
    size--;
    return data;
  }

  /**
   * Returns (without removing) the item at the front of the queue.
   * Time Complexity: O(1).
   *
   * @return the front item
   * @throws IllegalStateException if the queue is empty
   */
  public T peek() {
    if (isEmpty()) {
      throw new IllegalStateException("Cannot peek an empty queue.");
    }
    return front.data;
  }

  /**
   * @return true if the queue has no elements
   */
  public boolean isEmpty() {
    return front == null;
  }

  /**
   * @return the number of elements currently in the queue
   */
  public int size() {
    return size;
  }
}