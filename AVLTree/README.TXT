README.TXT

Run program by right-click running AVLTreeMain to see System.out.println results.

Then click on run-tests for AVLTreeTest to see various test cases.


Complexity

insert, delete, search all run in O(log n) time in the balanced AVL tree (height is O(log n)).
inOrderTraversal runs in O(n).

Edge cases:
    Duplicate keys: Ignored during insertion (the function returns early). This implementation models the tree as a set of unique keys. Tests assert size does not increase on duplicate inserts.
    Deleting non-existent keys: The recursion returns without setting deletedFlag; thus size remains unchanged. Tests check this.
    Height convention: Leaves have height 1, null is 0. Many AVL implementations use this convention; it works consistently with balance = height(left) - height(right).
    Flags for size: insertedFlag and deletedFlag allow the recursive helper to inform the public wrapper whether to change size. This avoids scanning/extra searches.
    Rebalancing after deletion: Deletion can unbalance many ancestors; by updating heights and calling rebalance at each recursion level, the tree becomes balanced up the path.

AVLTreeTest.java — detailed test explanations

    testSimpleInsertNoRotation()
        -Inserts 10, 5, 15 — a balanced tree that does not require rotations.
    
        -Asserts:
    
            -getSize() == 3
            
            -inOrderTraversal() equals [5, 10, 15] (sorted order)
            
            -search(5) is true, search(7) is false
    
        -Purpose: sanity check BST property and search behavior.
    
    testLLRotation()
        -Inserts 30, 20, 10 (descending). This creates a left-left heavy situation at root 30.
        
        -After rebalancing, the new root should be 20.
        
        -Asserts getRootKey() == 20 and inorder [10, 20, 30].
        
        -Purpose: verifies right rotation (LL case).

    ASCII example:
    Before insertion complete:
    
      30
     /
    20
    /
    10
    
    
    After right rotation:
    
      20
     /  \
    10  30

testRRRotation()

    -Inserts 10, 20, 30 (ascending). Right-right heavy at root.
    
    -After rotateLeft, root should be 20. Asserts accordingly.
    
    -Purpose: verifies left rotation (RR case).

testLRRotation()

    -Inserts 30, 10, 20, producing a left-right case at 30:
    
    -30 left child 10 has right child 20.
    
    -Expected root after double rotation is 20.

Purpose: verifies left-right double rotation.

    ASCII before:
    
      30
     /
    10
     \
     20


LR fix: rotateLeft(10) → then rotateRight(30) → root 20.

testRLRotation()

    -Inserts 10, 30, 20 producing right-left case at 10:
    
    -10 right child 30 has left child 20.
    
    -After double rotation root should be 20.
    
    -Purpose: verifies right-left double rotation.

testDeleteAndBalance()

    -First builds a balanced tree: {50,30,70,20,40,60,80}.
    
    -Deletes a leaf 20 — checks size reduced, search(20) false, and inorder remains sorted.
    
    -Inserts 25, then deletes 30 to test deleting a node with children (complex deletion).
    
    -Asserts:
    
        -inOrderTraversal() is sorted and size is correct.
    
    -Purpose: tests deletion across the three deletion cases (leaf, one child, two children) and verifies tree remains balanced/sorted afterwards.

testDuplicateInsert()

    -Insert 10 twice; checks size remains 1 and inorder [10].
    
    -Purpose: ensure duplicates are ignored.
    
testDeleteNonExistent()
    
    -Insert 10, 20, then delete 5 (not present).
    
    -Asserts size unchanged and inorder equal [10,20].
    
    -Purpose: ensure safe no-op on deleting absent keys.

testSearchOperations()

    -Inserts several keys, asserts search(key) true for each inserted key, and false for keys that weren't inserted.
    
    -Purpose: check search correctness.

testLargeTreeInsertionsMaintainOrderAndSize()

    -Insert 1..100 sequentially (this would cause many rotations if balancing were wrong).
    
    -Asserts size == 100, inorder list equals [1..100], and search returns true for each.
    
    -Has a timeout = 2000 ms to avoid tests hanging forever.
    
    -Purpose: stress test correctness and performance.