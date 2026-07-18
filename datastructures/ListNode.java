package datastructures;

/**
 * A single node in the linked structure backing CustomLinkedList,
 * holding a data element and a reference to the next node.
 *
 * Package-private — purely an internal implementation detail of
 * CustomLinkedList.
 *
 * @param <T> the type of data held in this node
 */
class ListNode<T> {
  T data;
  ListNode<T> next;

  ListNode(T data) {
    this.data = data;
    this.next = null;
  }
}