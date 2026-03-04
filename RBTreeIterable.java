import java.util.Iterator;
import java.util.Stack;
import java.util.NoSuchElementException;

/**
 * This class extends RedBlackTree into a tree that supports iterating over the values it
 * stores in sorted, ascending order.
 */
public class RBTreeIterable<T extends Comparable<T>>
    extends RedBlackTree<T> implements IterableSortedCollection<T> {

    private Comparable<T> iteratorMin = null;
    private Comparable<T> iteratorMax = null;

    /**
     * Allows setting the start (minimum) value of the iterator.
     */
    public void setIteratorMin(Comparable<T> min) {
        this.iteratorMin = min;
    }

    /**
     * Allows setting the stop (maximum) value of the iterator.
     */
    public void setIteratorMax(Comparable<T> max) {
        this.iteratorMax = max;
    }

    /**
     * Returns an iterator over the values stored in this tree.
     */
    public Iterator<T> iterator() {
        return new TreeIterator<T>(root, iteratorMin, iteratorMax);
    }

    /**
     * Nested class for Iterator objects created for this tree.
     */
    protected static class TreeIterator<R extends Comparable<R>> implements Iterator<R> {

        Comparable<R> min = null;
        Comparable<R> max = null;
        Stack<BinaryNode<R>> stack = null;

        public TreeIterator(BinaryNode<R> root, Comparable<R> min, Comparable<R> max) {
            this.min = min;
            this.max = max;
            this.stack = new Stack<>();
            updateStack(root);
        }

        /**
         * Helper method for initializing and updating the stack.
         */
        private void updateStack(BinaryNode<R> node) {

            while (node != null) {

                if (min != null && node.data.compareTo((R)min) < 0) {
                    node = node.right;
                }

                else if (max != null && node.data.compareTo((R)max) > 0) {
                    node = node.left;
                }

                else {
                    stack.push(node);
                    node = node.left;
                }
            }
        }

        /**
         * Returns true if the iterator has another value.
         */
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        /**
         * Returns the next value in the iterator.
         */
        public R next() {

            if (!hasNext())
                throw new NoSuchElementException();

            BinaryNode<R> node = stack.pop();
            R result = node.data;

            updateStack(node.right);

            return result;
        }
    }
}
