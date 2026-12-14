import java.util.*;

public class TypeRightRecursion {

    // 1. Factorial: base case + recursive case, O(n) time and stack space
    static long fact(int n) {
        if (n <= 1) return 1;
        return n * fact(n - 1);
    }

    // 2. Work BEFORE vs. AFTER the recursive call
    static void printDown(int n) {
        if (n == 0) return;
        System.out.print(n + " "); 
        printDown(n - 1);   // 5 4 3 2 1
    }

    static void printUp(int n) {
        if (n == 0) return;
        printUp(n - 1); 
        System.out.print(n + " ");     // 1 2 3 4 5
    }

    // 3. Palindrome check with two indices, O(n)
    static boolean isPal(String s, int l, int r) {
        if (l >= r) return true;
        return s.charAt(l) == s.charAt(r) && isPal(s, l + 1, r - 1);
    }

    // 4. Fast power by halving the exponent, O(log n)
    static double powFast(double x, int n) {
        if (n == 0) return 1;
        double h = powFast(x, n / 2);  
        return (n % 2 == 0) ? h * h : h * h * x;
    }

    // 5. Count nested config items (Module 2 engine task)
    static class Node { 
        String name; 
        List<Node> kids = new ArrayList<>();
        Node(String name) { this.name = name; } 
    }

    static int count(Node n) {
        int c = 1;
        for (Node k : n.kids) c += count(k);
        return c;
    }

    // 6. Backtracking: subsets (2^n) and permutations (n!)
    static void subsets(int[] a, int i, List<Integer> c, List<List<Integer>> r) {
        if (i == a.length) { r.add(new ArrayList<>(c)); return; }
        subsets(a, i + 1, c, r);                 // leave a[i]
        c.add(a[i]);                               // choose a[i]
        subsets(a, i + 1, c, r);                 // explore
        c.remove(c.size() - 1);                  // undo
    }

    static void perms(int[] a, boolean[] used, List<Integer> c, List<List<Integer>> r) {
        if (c.size() == a.length) { r.add(new ArrayList<>(c)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            used[i] = true; c.add(a[i]);           // choose
            perms(a, used, c, r);                // explore
            c.remove(c.size() - 1); used[i] = false;   // undo
        }
    }

    // 7. Fibonacci: naive O(2^n), memoised O(n), iterative O(1) space
    static long fibNaive(int n) { 
        return n <= 1 ? n : fibNaive(n-1) + fibNaive(n-2); 
    }

    static long[] memo = new long[100];
    static long fibMemo(int n) {
        if (n <= 1) return n;
        if (memo[n] != 0) return memo[n];            // cache hit
        return memo[n] = fibMemo(n - 1) + fibMemo(n - 2);
    }

    static long fibLoop(int n) {
        long a = 0, b = 1;
        for (int i = 0; i < n; i++) { long t = a + b; a = b; b = t; }  
        return a;
    }

    // 8. Missing base case -> StackOverflowError
    static int depth = 0;
    static void dive() { depth++; dive(); }

    public static void main(String[] args) {
        System.out.println(fact(5));                         // 120
        printDown(5); System.out.println(); printUp(5); System.out.println();
        System.out.println(isPal("level", 0, 4));            // true
        System.out.println(powFast(2, 10));                  // 1024.0

        Node root = new Node("root"), a = new Node("a");
        root.kids.add(a); a.kids.add(new Node("b")); root.kids.add(new Node("c"));
        System.out.println(count(root));                     // 4

        List<List<Integer>> r = new ArrayList<>();
        subsets(new int[]{1, 2, 3}, 0, new ArrayList<>(), r);
        System.out.println(r.size());                        // 8
        r.clear();
        perms(new int[]{1, 2, 3}, new boolean[3], new ArrayList<>(), r);
        System.out.println(r.size());                        // 6

        System.out.println(fibNaive(20) + " " + fibMemo(40) + " " + fibLoop(40));

        try { dive(); }
        catch (StackOverflowError e) { System.out.println("Overflow at " + depth); }
    }
}
