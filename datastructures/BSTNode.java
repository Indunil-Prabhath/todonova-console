package datastructures;

/**
 * A single node in a BinarySearchTree, holding a data element and
 * references to its left and right child nodes.
 *
 * Package-private — purely an internal implementation detail of
 * BinarySearchTree.
 *
 * @param <T> the type of data held in this node
 */
class BSTNode<T extends Comparable<T>> {
  T data;
  BSTNode<T> left;
  BSTNode<T> right;

  BSTNode(T data) {
    this.data = data;
    this.left = null;
    this.right = null;
  }
}