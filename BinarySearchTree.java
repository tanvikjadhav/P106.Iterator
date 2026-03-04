public class BinarySearchTree<T extends Comparable<T>> implements SortedCollection<T> {

  protected BinaryNode<T> root;
  protected int size = 0;

  @Override
  public void insert(T data) {
    if (data == null)
      throw new NullPointerException();

    BinaryNode<T> newNode = new BinaryNode<>(data);

    if (root == null) {
      root = newNode;
      size++;
      return;
    }

    insertHelper(newNode, root);
    size++;
  }

  protected void insertHelper(BinaryNode<T> newNode, BinaryNode<T> subtree) {
    int cmp = newNode.getData().compareTo(subtree.getData());

    if (cmp <= 0) {
      if (subtree.getLeft() == null)
        subtree.setLeft(newNode);
      else
        insertHelper(newNode, subtree.getLeft());
    } else {
      if (subtree.getRight() == null)
        subtree.setRight(newNode);
      else
        insertHelper(newNode, subtree.getRight());
    }
  }

  @Override
  public boolean contains(Comparable<T> data) {
    if (data == null)
      return false;

    @SuppressWarnings("unchecked")
    T value = (T) data;

    BinaryNode<T> current = root;

    while (current != null) {
      int cmp = value.compareTo(current.getData());
      if (cmp == 0)
        return true;
      if (cmp < 0)
        current = current.getLeft();
      else
        current = current.getRight();
    }

    return false;
  }

  @Override
  public int size() {
    return size;
  }

  @Override
  public boolean isEmpty() {
    return size == 0;
  }

  @Override
  public void clear() {
    root = null;
    size = 0;
  }
}
