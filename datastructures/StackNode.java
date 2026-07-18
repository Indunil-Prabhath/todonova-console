package datastructures;

/**
 * A single node in a linked-structure, holding a data element and a
 * reference to the node beneath it in the stack.
 *
 * Package-private (no access modifier) because StackNode is purely an
 * internal implementation detail of CustomStack — no code outside this
 * package should ever construct or manipulate a StackNode directly.
 *
 * @param <T> the type of data held in this node
 */
class StackNode<T> {
  T data;
  StackNode<T> next;

  StackNode(T data) {
    this.data = data;
    this.next = null;
  }
}