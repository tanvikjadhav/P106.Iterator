import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * RedBlackTree implementation that extends BSTRotation.
 * This class handles the insertion and self-balancing logic required for 
 * Red-Black Tree properties, ensuring O(log N) search and insert time.
 * * @author [Your Name]
 */
public class RedBlackTree<T extends Comparable<T>> extends BSTRotation<T> {

    /**
     * Overrides the rotate method to ensure that parent (up) pointers are
     * updated during a rotation, which is not handled by the base BSTRotation.
     */
    @Override
    protected void rotate(BinaryNode<T> child, BinaryNode<T> parent) {
        if (child == null || parent == null) return;
        BinaryNode<T> grandparent = parent.getUp();

        // 1. Perform the rotation and link children
        if (parent.getLeft() == child) { // Right Rotation
            parent.setLeft(child.getRight());
            if (child.getRight() != null) child.getRight().setUp(parent);
            child.setRight(parent);
        } else { // Left Rotation
            parent.setRight(child.getLeft());
            if (child.getLeft() != null) child.getLeft().setUp(parent);
            child.setLeft(parent);
        }

        // 2. Update parent (up) pointers
        child.setUp(grandparent);
        parent.setUp(child);

        // 3. Connect grandparent to the new subtree root
        if (grandparent == null) {
            this.root = child;
        } else if (grandparent.getLeft() == parent) {
            grandparent.setLeft(child);
        } else {
            grandparent.setRight(child);
        }
    }

    /**
     * Repairs red property violations (red node with a red parent).
     * @param newNode the newly inserted red node or node changed to red
     */
    protected void ensureRedProperty(RedBlackNode<T> newNode) {
        // Base case: root or no parent violation
        if (newNode == this.root || newNode.getUp() == null) return;

        RedBlackNode<T> parent = (RedBlackNode<T>) newNode.getUp();
        if (parent.isBlackNode()) return;

        RedBlackNode<T> grandparent = (RedBlackNode<T>) parent.getUp();
        if (grandparent == null) return;

        RedBlackNode<T> uncle = (grandparent.getLeft() == parent) 
            ? (RedBlackNode<T>) grandparent.getRight() 
            : (RedBlackNode<T>) grandparent.getLeft();

        // CASE 1: Uncle is Red (Recoloring)
        if (uncle != null && !uncle.isBlackNode()) {
            parent.isBlackNode = true;
            uncle.isBlackNode = true;
            grandparent.isBlackNode = false;
            ensureRedProperty(grandparent); // Recursive call for potential new violation
        } else {
            // CASE 2 & 3: Uncle is Black or Null (Rotations)
            if (grandparent.getLeft() == parent) {
                if (parent.getRight() == newNode) { // LR Zig-Zag
                    rotate(newNode, parent);
                    RedBlackNode<T> temp = parent;
                    parent = newNode;
                    newNode = temp;
                }
                // LL Line case
                parent.isBlackNode = true;
                grandparent.isBlackNode = false;
                rotate(parent, grandparent);
            } else {
                if (parent.getLeft() == newNode) { // RL Zig-Zag
                    rotate(newNode, parent);
                    RedBlackNode<T> temp = parent;
                    parent = newNode;
                    newNode = temp;
                }
                // RR Line case
                parent.isBlackNode = true;
                grandparent.isBlackNode = false;
                rotate(parent, grandparent);
            }
        }
    }

    /**
     * Inserts data into the tree and ensures it maintains RBT properties.
     * @param data the value to insert
     */
    @Override
    public void insert(T data) {
        if (data == null) throw new NullPointerException();

        RedBlackNode<T> newNode = new RedBlackNode<>(data);
        newNode.isBlackNode = false; // New nodes are always red

        if (this.root == null) {
            this.root = newNode;
        } else {
            // Manual traversal to ensure parent (up) pointers are set correctly
            BinaryNode<T> curr = this.root;
            BinaryNode<T> prev = null;
            while (curr != null) {
                prev = curr;
                int cmp = data.compareTo(curr.getData());
                if (cmp == 0) throw new IllegalArgumentException();
                curr = (cmp < 0) ? curr.getLeft() : curr.getRight();
            }
            newNode.setUp(prev);
            if (data.compareTo(prev.getData()) < 0) prev.setLeft(newNode);
            else prev.setRight(newNode);
        }

        ensureRedProperty(newNode);
        ((RedBlackNode<T>)this.root).isBlackNode = true; // Rule: root is black
    }

    // --- MANDATORY JUNIT TESTS ---

    /**
     * Tests Case 1: Uncle is Red. Triggers recoloring.
     * Implements logic from Quiz Q03.RBTInsert, Question 2.
     */
    @Test
    public void testRecoloring() {
        RedBlackTree<Integer> tree = new RedBlackTree<>();
        tree.insert(50); // Root (Black)
        tree.insert(30); // Left (Red)
        tree.insert(70); // Right (Red) - Uncle
        tree.insert(20); // Triggers Recolor: 30 & 70 become black, 50 stays black root
        
        RedBlackNode<Integer> rootNode = (RedBlackNode<Integer>) tree.root;
        assertTrue(((RedBlackNode<Integer>)rootNode.getLeft()).isBlackNode(), "Parent should be black");
        assertTrue(((RedBlackNode<Integer>)rootNode.getRight()).isBlackNode(), "Uncle should be black");
    }

    /**
     * Tests Case 2: Left-Left Line. Triggers Single Right Rotation.
     * Implements logic from Quiz Q03.RBTInsert, Question 1.
     */
    @Test
    public void testSingleRotation() {
        RedBlackTree<Integer> tree = new RedBlackTree<>();
        tree.insert(50);
        tree.insert(40);
        tree.insert(30); // Triggers Right Rotation at 50
        
        assertEquals(40, tree.root.getData(), "40 should be the new root");
        assertTrue(((RedBlackNode<Integer>)tree.root).isBlackNode(), "Root should be black");
    }

    /**
     * Tests Case 3: Right-Left Zig-Zag. Triggers Double Rotation.
     * Ensures rotation repairs tree when child is added in opposite direction of parent.
     */
    @Test
    public void testDoubleRotation() {
        RedBlackTree<Integer> tree = new RedBlackTree<>();
        tree.insert(50);
        tree.insert(70);
        tree.insert(60); // Triggers Right then Left rotation
        
        assertEquals(60, tree.root.getData(), "60 should be the new root");
        RedBlackNode<Integer> rootNode = (RedBlackNode<Integer>) tree.root;
        assertFalse(((RedBlackNode<Integer>)rootNode.getLeft()).isBlackNode(), "Left child should be red");
        assertFalse(((RedBlackNode<Integer>)rootNode.getRight()).isBlackNode(), "Right child should be red");
    }
}
