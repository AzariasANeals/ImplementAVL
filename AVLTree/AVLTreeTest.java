import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * JUnit 4 tests for AVLTree.
 *
 * Designed for BlueJ (which typically uses JUnit 4).
 */
public class AVLTreeTest {
    private AVLTree tree;

    @Before
    public void setUp() {
        tree = new AVLTree();
    }

    @Test
    public void testSimpleInsertNoRotation() {
        tree.insert(10);
        tree.insert(5);
        tree.insert(15);

        List<Integer> expected = new ArrayList<>();
        expected.add(5); expected.add(10); expected.add(15);

        assertEquals(3, tree.getSize());
        assertEquals(expected, tree.inOrderTraversal());
        assertTrue(tree.search(5));
        assertFalse(tree.search(7));
    }

    @Test
    public void testLLRotation() {
        // Left-Left case: insert in descending order -> rotate right
        tree.insert(30);
        tree.insert(20);
        tree.insert(10);

        assertEquals(3, tree.getSize());
        assertEquals(Integer.valueOf(20), tree.getRootKey()); // root should be 20 after rotation
        List<Integer> expected = List.of(10, 20, 30);
        assertEquals(expected, tree.inOrderTraversal());
    }

    @Test
    public void testRRRotation() {
        // Right-Right case: insert in ascending order -> rotate left
        tree.insert(10);
        tree.insert(20);
        tree.insert(30);

        assertEquals(Integer.valueOf(20), tree.getRootKey());
        List<Integer> expected = List.of(10, 20, 30);
        assertEquals(expected, tree.inOrderTraversal());
    }

    @Test
    public void testLRRotation() {
        // Left-Right case: causes left-right double rotation
        tree.insert(30);
        tree.insert(10);
        tree.insert(20);

        assertEquals(Integer.valueOf(20), tree.getRootKey());
        List<Integer> expected = List.of(10, 20, 30);
        assertEquals(expected, tree.inOrderTraversal());
    }

    @Test
    public void testRLRotation() {
        // Right-Left case: causes right-left double rotation
        tree.insert(10);
        tree.insert(30);
        tree.insert(20);

        assertEquals(Integer.valueOf(20), tree.getRootKey());
        List<Integer> expected = List.of(10, 20, 30);
        assertEquals(expected, tree.inOrderTraversal());
    }

    @Test
    public void testDeleteAndBalance() {
        // Build a balanced tree
        int[] keys = {50, 30, 70, 20, 40, 60, 80};
        for (int k : keys) tree.insert(k);
        assertEquals(7, tree.getSize());

        // Delete a leaf
        tree.delete(20);
        assertEquals(6, tree.getSize());
        assertFalse(tree.search(20));
        List<Integer> expectedAfterDelete1 = List.of(30, 40, 50, 60, 70, 80);
        assertEquals(expectedAfterDelete1, tree.inOrderTraversal());

        // Delete a node with one child
        tree.insert(25); // add a node to create a one-child scenario
        assertTrue(tree.search(25));
        tree.delete(30); // deleting 30 which has child 25 and 40 (depends on current structure)
        assertFalse(tree.search(30));

        // Ensure size decreased and the tree remains sorted
        assertEquals(tree.getSize(), tree.inOrderTraversal().size());
        List<Integer> inorder = tree.inOrderTraversal();
        for (int i = 1; i < inorder.size(); i++) {
            assertTrue(inorder.get(i-1) < inorder.get(i));
        }
    }

    @Test
    public void testDuplicateInsert() {
        tree.insert(10);
        tree.insert(10); // duplicate
        assertEquals(1, tree.getSize());
        List<Integer> expected = List.of(10);
        assertEquals(expected, tree.inOrderTraversal());
    }

    @Test
    public void testDeleteNonExistent() {
        tree.insert(10);
        tree.insert(20);
        int before = tree.getSize();
        tree.delete(5); // not present
        assertEquals(before, tree.getSize());
        List<Integer> expected = List.of(10, 20);
        assertEquals(expected, tree.inOrderTraversal());
    }

    @Test
    public void testSearchOperations() {
        int[] keys = {15, 10, 20, 8, 12, 16, 25};
        for (int k : keys) tree.insert(k);

        for (int k : keys) {
            assertTrue("Should find " + k, tree.search(k));
        }
        assertFalse(tree.search(999));
        assertFalse(tree.search(-5));
    }

    @Test(timeout = 2000)
    public void testLargeTreeInsertionsMaintainOrderAndSize() {
        // Insert 1..100 and validate
        for (int i = 1; i <= 100; i++) tree.insert(i);
        assertEquals(100, tree.getSize());

        List<Integer> inorder = tree.inOrderTraversal();
        assertEquals(100, inorder.size());
        for (int i = 1; i <= 100; i++) {
            assertEquals(Integer.valueOf(i), inorder.get(i - 1));
            assertTrue(tree.search(i));
        }
        assertFalse(tree.search(101));
    }
}
