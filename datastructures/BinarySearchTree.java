package datastructures;

import java.util.ArrayList;
import java.util.List;

/**
 * A generic Binary Search Tree (BST) implementation built from scratch,
 * supporting insert, search, delete, and inorder/preorder/postorder
 * traversal.
 *
 * The type parameter T must implement Comparable<T>, since the BST's
 * structure depends entirely on being able to order elements relative
 * to one another.
 *
 * IMPORTANT LIMITATION (by design, not oversight): this is a plain,
 * unbalanced BST. Its O(log n) performance for insert/search/delete
 * is only the AVERAGE case, assuming reasonably random insertion
 * order. If elements are inserted in already-sorted order, the tree
 * degenerates into a linked-list shape, and all operations become
 * O(n). Self-balancing variants (AVL, Red-Black) solve this but are
 * out of scope here — this class demonstrates the foundational
 * mechanics they build upon.
 *
 * @param <T> the element type, must be Comparable
 */
public class BinarySearchTree<T extends Comparable<T>> {

  private BSTNode<T> root;
  private int size;

  public BinarySearchTree() {
    this.root = null;
    this.size = 0;
  }

  /**
   * Inserts a new element into the tree, maintaining the BST
   * property. Duplicate values (compareTo == 0) are ignored.
   *
   * Time Complexity: O(log n) average, O(n) worst case (degenerate
   * tree) — see class-level Javadoc.
   *
   * @param value the element to insert
   */
  public void insert(T value) {
    root = insertRecursive(root, value);
  }

  /**
   * Recursive helper for insert. Returns the (possibly new) subtree
   * root after insertion, which the caller relinks into its parent.
   * This "return the new subtree root and relink" pattern is the
   * standard idiom for recursive tree mutation in Java, since we
   * have no direct pointer-to-pointer mechanism like C/C++.
   */
  private BSTNode<T> insertRecursive(BSTNode<T> node, T value) {
    if (node == null) {
      size++;
      return new BSTNode<>(value);
    }

    int comparison = value.compareTo(node.data);
    if (comparison < 0) {
      node.left = insertRecursive(node.left, value);
    } else if (comparison > 0) {
      node.right = insertRecursive(node.right, value);
    }
    // comparison == 0: duplicate, ignore (no change to tree)

    return node;
  }

  /**
   * Searches for an element equal to the given target value.
   *
   * Time Complexity: O(log n) average, O(n) worst case.
   *
   * @param target the value to search for
   * @return the matching element, or null if not found
   */
  public T search(T target) {
    BSTNode<T> result = searchRecursive(root, target);
    return (result == null) ? null : result.data;
  }

  private BSTNode<T> searchRecursive(BSTNode<T> node, T target) {
    if (node == null) {
      return null; // reached a leaf's child (empty spot): not found
    }

    int comparison = target.compareTo(node.data);
    if (comparison == 0) {
      return node;
    } else if (comparison < 0) {
      return searchRecursive(node.left, target);
    } else {
      return searchRecursive(node.right, target);
    }
  }

  /**
   * Removes the element equal to the given target value, if present.
   * Handles all three structural cases of BST deletion:
   * 1. Node has no children (leaf) — simply remove it.
   * 2. Node has one child — replace the node with its child.
   * 3. Node has two children — replace the node's value with its
   * INORDER SUCCESSOR (the smallest value in its right subtree),
   * then delete that successor node from the right subtree.
   *
   * Time Complexity: O(log n) average, O(n) worst case.
   *
   * @param target the value to remove
   */
  public void delete(T target) {
    root = deleteRecursive(root, target);
  }

  private BSTNode<T> deleteRecursive(BSTNode<T> node, T target) {
    if (node == null) {
      return null; // target not found in this subtree; nothing to do
    }

    int comparison = target.compareTo(node.data);
    if (comparison < 0) {
      node.left = deleteRecursive(node.left, target);
    } else if (comparison > 0) {
      node.right = deleteRecursive(node.right, target);
    } else {
      // Found the node to delete.

      // Case 1: no children (leaf)
      if (node.left == null && node.right == null) {
        size--;
        return null;
      }

      // Case 2: exactly one child — replace node with that child
      if (node.left == null) {
        size--;
        return node.right;
      }
      if (node.right == null) {
        size--;
        return node.left;
      }

      // Case 3: two children — find inorder successor (smallest
      // value in the right subtree), copy its value into this
      // node, then delete the successor from the right subtree.
      T successorValue = findMin(node.right);
      node.data = successorValue;
      node.right = deleteRecursive(node.right, successorValue);
      // Note: size-- happens inside the recursive call above,
      // when it hits the successor's own leaf/one-child case.
    }

    return node;
  }

  /**
   * Finds the smallest value in a subtree by walking as far left
   * as possible. Used to find the inorder successor during deletion.
   *
   * Time Complexity: O(log n) average, O(n) worst case (proportional
   * to the height of the subtree).
   */
  private T findMin(BSTNode<T> node) {
    while (node.left != null) {
      node = node.left;
    }
    return node.data;
  }

  /**
   * Returns all elements in ascending sorted order (Left, Node, Right).
   * Time Complexity: O(n) — every node is visited exactly once.
   */
  public List<T> inorderTraversal() {
    List<T> result = new ArrayList<>();
    inorderRecursive(root, result);
    return result;
  }

  private void inorderRecursive(BSTNode<T> node, List<T> result) {
    if (node == null)
      return;
    inorderRecursive(node.left, result);
    result.add(node.data);
    inorderRecursive(node.right, result);
  }

  /**
   * Returns all elements in preorder (Node, Left, Right).
   * Time Complexity: O(n).
   */
  public List<T> preorderTraversal() {
    List<T> result = new ArrayList<>();
    preorderRecursive(root, result);
    return result;
  }

  private void preorderRecursive(BSTNode<T> node, List<T> result) {
    if (node == null)
      return;
    result.add(node.data);
    preorderRecursive(node.left, result);
    preorderRecursive(node.right, result);
  }

  /**
   * Returns all elements in postorder (Left, Right, Node).
   * Time Complexity: O(n).
   */
  public List<T> postorderTraversal() {
    List<T> result = new ArrayList<>();
    postorderRecursive(root, result);
    return result;
  }

  private void postorderRecursive(BSTNode<T> node, List<T> result) {
    if (node == null)
      return;
    postorderRecursive(node.left, result);
    postorderRecursive(node.right, result);
    result.add(node.data);
  }

  public boolean isEmpty() {
    return root == null;
  }

  public int size() {
    return size;
  }
}