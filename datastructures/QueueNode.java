package datastructures;

/**
 * A single node in the linked structure backing CustomQueue, holding
 * a data element and a reference to the next node in line.
 *
 * Package-private — purely an internal implementation detail of
 * CustomQueue.
 *
 * @param <T> the type of data held in this node
 */
class QueueNode<T> {
  T data;
  QueueNode<T> next;

  QueueNode(T data) {
    this.data = data;
    this.next = null;
  }
}