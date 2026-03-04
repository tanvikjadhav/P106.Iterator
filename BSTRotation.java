public class BSTRotation<T extends Comparable<T>> extends BinarySearchTree<T> {

  protected void rotate(BinaryNode<T> child, BinaryNode<T> parent) {
    if (child == null || parent == null)
      throw new IllegalArgumentException();

    boolean leftCase = parent.left == child;
    boolean rightCase = parent.right == child;

    if (!leftCase && !rightCase)
      throw new IllegalArgumentException();

    BinaryNode<T> grandparent = findParent(root, parent);

    if (leftCase) {
      BinaryNode<T> childRight = child.right;
      parent.left = childRight;
      child.right = parent;
    } else {
      BinaryNode<T> childLeft = child.left;
      parent.right = childLeft;
      child.left = parent;
    }

    if (grandparent == null)
      root = child;
    else if (grandparent.left == parent)
      grandparent.left = child;
    else
      grandparent.right = child;
  }

  private BinaryNode<T> findParent(BinaryNode<T> subtreeRoot, BinaryNode<T> target) {
    if (subtreeRoot == null || subtreeRoot == target)
      return null;

    if (subtreeRoot.left == target || subtreeRoot.right == target)
      return subtreeRoot;

    BinaryNode<T> left = findParent(subtreeRoot.left, target);
    if (left != null)
      return left;

    return findParent(subtreeRoot.right, target);
  }
}
