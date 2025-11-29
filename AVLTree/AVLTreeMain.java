public class AVLTreeMain {
    public static void main(String[] args) {

        AVLTree tree = new AVLTree();

        System.out.println("===== AVL TREE TESTING =====");

        // -----------------------------
        // INSERTION TESTS
        // -----------------------------
        int[] insertValues = {10, 20, 30, 40, 50, 25};

        System.out.println("\n--- INSERTING VALUES ---");
        for (int val : insertValues) {
            System.out.println("Insert: " + val);
            tree.insert(val);
            System.out.println("Current Inorder: " + tree.inOrderTraversal());
            System.out.println("Root: " + tree.getRootKey() + " | Size: " + tree.getSize());
        }

        // -----------------------------
        // SEARCH TESTS
        // -----------------------------
        System.out.println("\n--- SEARCH TESTS ---");
        int[] searchValues = {30, 100, 25, 5};
        for (int val : searchValues) {
            System.out.println("Search " + val + ": " + (tree.search(val) ? "Found" : "Not Found"));
        }

        // -----------------------------
        // DELETION TESTS
        // -----------------------------
        System.out.println("\n--- DELETION TESTS ---");

        int[] deleteValues = {50, 40, 20, 25};
        for (int val : deleteValues) {
            System.out.println("\nDelete: " + val);
            tree.delete(val);
            System.out.println("Current Inorder: " + tree.inOrderTraversal());
            System.out.println("Root: " + tree.getRootKey() + " | Size: " + tree.getSize());
        }

        // -----------------------------
        // FINAL STRUCTURE
        // -----------------------------
        System.out.println("\n===== FINAL TREE STATE =====");
        System.out.println("Final Inorder Traversal : " + tree.inOrderTraversal());
        System.out.println("Final Root Key          : " + tree.getRootKey());
        System.out.println("Final Size              : " + tree.getSize());

        System.out.println("\n===== TEST COMPLETE =====");
    }
}
