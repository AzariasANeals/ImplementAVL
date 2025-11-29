import java.util.ArrayList;
import java.util.List;

/**
 * AVL Tree implementation supporting insertion, deletion, search, and inorder traversal.
 *
 * Notes:
 * - Duplicate inserts are ignored.
 * - Deleting a non-existent key does nothing.
 *
 * Public helper methods included for testing:
 * - getRootKey(): returns the key at the root (or null if empty).
 * - getSize(): returns number of unique keys stored.
 */
public class AVLTree {
    
    /**
     * Each Node stores an int key, pointers to the left and right children, and an int height.
     *      - Height is defined as 1+max(height(left), height(right)). Leaf nodes have height 1
     *      (this implementation uses leaf = 1, null = 0)
     */
    private class Node {
        int key;
        Node left, right;
        int height;

        Node(int key) {
            this.key = key;
            this.height = 1; // leaf has height 1
        }
    }
    
    /**
     * root points to the tree root
     * 
     * size tracks number of unique keys present
     * 
     * insertedFlag/deletedFlag are used inside the recursive wrappers to know whether
     * an insertion/deletion has actually modified the tree. This is useful to update size only
     * when appropriate.
     */
    private Node root;
    private int size;

    // Flags used in public wrapper methods to detect whether a change actually happened
    private boolean insertedFlag;
    private boolean deletedFlag;

    // ---------- Public API ----------

    /** Inserts key into the AVL tree. Duplicates are ignored.
     * - Sets insertedFlag = false
     * - Calls root = insert(root, key), the recursive helper that returns the new subtree root.
     * - After insert returns, if insertedFlag is true the size is implemented.
     * 
     * We use flags because the recursive insert ignores duplicate keys, so we need to know whether we 
     * actually created a new node.
    */
    public void insert(int key) {
        insertedFlag = false;
        root = insert(root, key);
        if (insertedFlag) size++;
    }

    /** Deletes key from the AVL tree. If key not present, does nothing. 
     * - Sets deletedFlag = false
     * - Calls root = delete(root, key)
     * - If deletedFlag is true, decrements size.
     * 
     * Once again flags are used so deleted a non-existent key does not change the size.
     * 
    */
    public void delete(int key) {
        deletedFlag = false;
        root = delete(root, key);
        if (deletedFlag) size--;
    }

    /** Returns true if key is present.
     * - Calls recursive search(root, key) returns true if found and false otherwise.
    */
    public boolean search(int key) {
        return search(root, key);
    }

    /** Returns keys in ascending order. 
     * - Collects keys into a list via in-order traversal (left, node, right), returning the list
     * - This is important for tests! In-order should always be sorted in ascending order if the tree
     *   is a correct BST
    */
    public List<Integer> inOrderTraversal() {
        List<Integer> result = new ArrayList<>();
        inOrderTraversal(root, result);
        return result;
    }

    /** For tests: returns the key at the root, or null if empty. */
    public Integer getRootKey() {
        return (root == null) ? null : Integer.valueOf(root.key);
    }

    /** For tests: number of unique keys stored */
    public int getSize() {
        return size;
    }

    // ---------- Internal Helpers ----------
    /**
     * 1. if node is null --> create new Node(key), set insertedFlag = true, then return a new node
     * 2. If key < node.key --> node.left = insert(node.left, key)
     * 3. Else if key > node.key --> node.right = insert(node.right, key)
     * 4. Else (duplicate key) --> return node (do nothing)
     * 5. After child changed (or not), call updateHeight(node) then rebalance(node) and return the node root.
     * 
     * - Recursively descents like a BST insert
     * - After inserting, the function updates heights bottom-up and rebalances where needed
     * - Because insertedFlag is set when a new node is constructed, the top-level insert can decide whether to
     * increase size
     */
    private Node insert(Node node, int key) {
        if (node == null) {
            insertedFlag = true;
            return new Node(key);
        }

        if (key < node.key) {
            node.left = insert(node.left, key);
        } else if (key > node.key) {
            node.right = insert(node.right, key);
        } else {
            // Duplicate key: ignore insertion
            return node;
        }

        // update height and balance
        updateHeight(node);
        return rebalance(node);
    }
    
    /**
     * 1. If node == null --> return null (key not found)
     * 2. If key < node.key --> recurse left
     * 3. Else if key > node.key --> recurse right
     * 4. Else (found node to delete):
     *      - Set deletedFlag == true
     *      - If node.left == null || node.right == null:
     *          - If both children null --> node = null (remove leaf)
     *          - Else replace node with its non-null child (this deletes while preserving subtree)\
     *      - Else (two children):
     *          - Find inorder successor: minValueNode(node.right) (smallest node in right subtree)
     *          - Copy successor.key into node.key
     *          - Delete the successor from node.right by calling delete(node.right, successor.key)
     * 5. After deletion adjustments, if node == null return null (case where the root node was removed)
     * 6. Otherwise updateHeight(node), then rebalance(node), and return node
     * 
     * - Standard BST deletion procedure for three cases: leaf, one child, two children.
     * - For two children we use the inorder successor (smallest in right subtree). This maintains BST order
     * - After modifications we update heights and rebalance going up the recursion
     */
    private Node delete(Node node, int key) {
        if (node == null) return null;

        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            // found node to delete
            deletedFlag = true;

            // node with only one child or no child
            if (node.left == null || node.right == null) {
                Node temp = (node.left != null) ? node.left : node.right;
                // No child
                if (temp == null) {
                    node = null;
                } else {
                    node = temp;
                }
            } else {
                // node with two children: get inorder successor (smallest in right subtree)
                Node successor = minValueNode(node.right);
                node.key = successor.key;
                node.right = delete(node.right, successor.key);
            }
        }

        // if tree had only one node and got deleted
        if (node == null) return null;

        // update height and rebalance
        updateHeight(node);
        return rebalance(node);
    }
    
    /**
     * Search recursion: check node == null (false), equals (true), else recurse left or right depending
     * on comparison
     */
    private boolean search(Node node, int key) {
        if (node == null) return false;
        if (key == node.key) return true;
        return (key < node.key) ? search(node.left, key) : search(node.right, key);
    }
    
    /**
     * Adds leftsubtree results, then node.key, then right subtree results. This ensures ascending order.
     */
    private void inOrderTraversal(Node node, List<Integer> out) {
        if (node == null) return;
        inOrderTraversal(node.left, out);
        out.add(node.key);
        inOrderTraversal(node.right, out);
    }

    // ---------- AVL balancing ----------
    
    /**
     * Algorithm:
     *  - Compute balance = getBalance(node)
     *  - If balance > 1 (left heavy):
     *      - If getBalance(node.left) >= 0 --> Left-Left (LL) case --> rotateRight(node)
     *      - Else --> Left-Right (LR) case --> node.left = rotateLeft(node.left) then rotateRight(node)
     *  - If balance < -1 (right heavy):
     *      - If getBalance(node.right) <= 0 --> Right-Right (RR) case --> rotateLeft(node)
     *      - Else --> Right-Left (RL) case --> node.right = rotateRight(node.right) then rotateLeft(node)
     *  - Else return node unchanged
     *  
     *  We check child balances because a heavy node can be corrected with either a single or double rotation
     *  depending on whether the heavy side's child is leaning toward the same side or the opposite.
     */
    private Node rebalance(Node node) {
        int balance = getBalance(node);

        // Left heavy
        if (balance > 1) {
            if (getBalance(node.left) >= 0) {
                // Left-Left
                return rotateRight(node);
            } else {
                // Left-Right
                node.left = rotateLeft(node.left);
                return rotateRight(node);
            }
        }

        // Right heavy
        if (balance < -1) {
            if (getBalance(node.right) <= 0) {
                // Right-Right
                return rotateLeft(node);
            } else {
                // Right-Left
                node.right = rotateRight(node.right);
                return rotateLeft(node);
            }
        }

        // already balanced
        return node;
    }

    /**
     * rotateRight(Node y) -- Used for LL
     * 
     * 1. x = y.left
     * 2. T2 = x.right
     * 3. x.right = y
     * 4. y.left = T2
     * 5. Update heights of y, then x
     * 6. Return x (new subtree root)
     * 
     * Before:

          y
         /
        x
         \
          T2
     * 
     * After:
     * 
     *     x
            \
             y
            /
          T2
     *  
     */
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        // Perform rotation
        x.right = y;
        y.left = T2;

        // Update heights
        updateHeight(y);
        updateHeight(x);

        // Return new root
        return x;
    }

    
    /**
     * rotateLeft(Node x) -- Used for RR
     * 
     * Before:

          x
           \
            y
           /
          T2
        
        1. y = x.right
        2. T2 = y.left
        3. y.left = x
        4. x.right = T2
        5. Update heights x, y
        6. Return y (new subtree root)
        
        After:
        
            y
           /
          x
           \
           T2  
           
        Double rotations (LR and RL) are combinations
        - LR: first rotateLeft(node.left) then rotateRight(node)
        - RL: first rotateRight(node.right) then rotateLeft(node)
     */
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        // Perform rotation
        y.left = x;
        x.right = T2;

        // Update heights
        updateHeight(x);
        updateHeight(y);

        // Return new root
        return y;
    }
    
    /**
     * This is called whenever subtree shape may have changed.
     */
    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }
    
    /**
     * With this convention: null nodes will have height 0 and leaf nodes have height 1.
     */
    private int height(Node n) {
        return (n == null) ? 0 : n.height;
    }
    
    /**
     * Returns height(n.left) - height(n.right)
     * Balance > +1 --> left-heavy
     * Balance < -1 --> right-heavy
     * If balance is between -1 and +1 --> balanced.
     */
    private int getBalance(Node n) {
        return (n == null) ? 0 : height(n.left) - height(n.right);
    }
    
    /**
     * Walks left until it finds the left-most node (smallest key). This is used in deletion when 
     * replacing a node with its inorder successor.
     */
    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) current = current.left;
        return current;
    }
}
