import java.util.Iterator;
import java.util.Stack;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * This class extends RedBlackTree into a tree that supports iterating over the
 * values it stores in sorted, ascending order.
 */
public class RBTreeIterable<T extends Comparable<T>>
    extends RedBlackTree<T> implements IterableSortedCollection<T> {

    private Comparable<T> iteratorMin = null;
    private Comparable<T> iteratorMax = null;

    /**
     * Allows setting the start (minimum) value of the iterator.
     *
     * @param min minimum value, or null for no lower bound
     */
    public void setIteratorMin(Comparable<T> min) {
        this.iteratorMin = min;
    }

    /**
     * Allows setting the stop (maximum) value of the iterator.
     *
     * @param max maximum value, or null for no upper bound
     */
    public void setIteratorMax(Comparable<T> max) {
        this.iteratorMax = max;
    }

    /**
     * Returns an iterator over the values stored in this tree.
     *
     * @return iterator through tree values in sorted order
     */
    public Iterator<T> iterator() {
        return new TreeIterator<T>(root, iteratorMin, iteratorMax);
    }

    /**
     * Nested class for Iterator objects created for this tree.
     */
    protected static class TreeIterator<R extends Comparable<R>>
        implements Iterator<R> {

        protected Comparable<R> min = null;
        protected Comparable<R> max = null;
        protected Stack<BinaryNode<R>> stack = null;

        /**
         * Creates a new iterator.
         *
         * @param root root of the tree
         * @param min lower bound, or null
         * @param max upper bound, or null
         */
        public TreeIterator(BinaryNode<R> root,
                            Comparable<R> min,
                            Comparable<R> max) {
            this.min = min;
            this.max = max;
            this.stack = new Stack<BinaryNode<R>>();
            updateStack(root);
        }

        /**
         * Adds nodes to the stack so that the next smallest valid node is on top.
         *
         * This method follows the assignment specification:
         * - If node is null, return.
         * - If node.data < min, recurse right.
         * - Otherwise, push node and recurse left.
         *
         * @param node root of subtree to process
         */
        private void updateStack(BinaryNode<R> node) {
            if (node == null) {
                return;
            }

            if (min != null && node.data.compareTo((R) min) < 0) {
                updateStack(node.right);
            } else {
                stack.push(node);
                updateStack(node.left);
            }
        }

        /**
         * Returns true if another value exists within the max bound.
         *
         * @return true if next() can be called
         */
        public boolean hasNext() {
            if (stack.isEmpty()) {
                return false;
            }

            if (max != null && stack.peek().data.compareTo((R) max) > 0) {
                return false;
            }

            return true;
        }

        /**
         * Returns the next value in sorted order.
         *
         * @return next value
         * @throws NoSuchElementException if no more values exist
         */
        public R next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            BinaryNode<R> node = stack.pop();
            R result = node.data;

            // Process the right subtree of the returned node
            updateStack(node.right);

            return result;
        }
    }

    /**
     * Tests iterator traversal on integers without bounds.
     */
    @Test
    public void testIntegerIterator() {
        RBTreeIterable<Integer> tree = new RBTreeIterable<Integer>();

        tree.insert(10);
        tree.insert(5);
        tree.insert(20);
        tree.insert(15);

        Iterator<Integer> it = tree.iterator();

        assertEquals(5, it.next());
        assertEquals(10, it.next());
        assertEquals(15, it.next());
        assertEquals(20, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Tests iterator with a minimum bound.
     */
    @Test
    public void testIteratorMinBound() {
        RBTreeIterable<Integer> tree = new RBTreeIterable<Integer>();

        tree.insert(10);
        tree.insert(5);
        tree.insert(20);
        tree.insert(15);

        tree.setIteratorMin(10);

        Iterator<Integer> it = tree.iterator();

        assertEquals(10, it.next());
        assertEquals(15, it.next());
        assertEquals(20, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Tests iterator with both minimum and maximum bounds.
     */
    @Test
    public void testIteratorMinMaxBound() {
        RBTreeIterable<Integer> tree = new RBTreeIterable<Integer>();

        tree.insert(10);
        tree.insert(5);
        tree.insert(20);
        tree.insert(15);

        tree.setIteratorMin(10);
        tree.setIteratorMax(15);

        Iterator<Integer> it = tree.iterator();

        assertEquals(10, it.next());
        assertEquals(15, it.next());
        assertFalse(it.hasNext());
    }
}
