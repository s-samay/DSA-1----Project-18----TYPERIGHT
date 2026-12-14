import java.util.*;

public class TypeRightEngine {
    static long ops = 0;                                  // operation counter
    static Set<String> dictionary = new HashSet<>();

    // Cleans input: trims spaces, strips trailing punctuation, lowercases
    static String normalise(String w) {
        if (w == null) return "";
        return w.trim().replaceAll("\\p{Punct}+$", "").toLowerCase();
    }

    // Step 2. Brute force: O(n) per word, O(n^2) for n queries, O(1) space
    static boolean isWordValidBrute(String[] dict, String word) {
        for (int i = 0; i < dict.length; i++) {
            ops++;                                        // count each comparison
            if (dict[i].equalsIgnoreCase(word)) return true;
        }
        return false;                                     // worst case: n comparisons
    }

    // Step 4A. Sort once O(n log n), then binary search O(log n) per word
    static boolean isWordValidBinary(String[] sorted, String word) {
        int lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1, cmp = sorted[mid].compareTo(word);
            if (cmp == 0) return true;
            if (cmp < 0) lo = mid + 1; else hi = mid - 1;
        }
        return false;
    }

    // Step 4B (optimal). Index the dictionary once -> O(n) time, O(n) space
    static void loadDictionary(String[] words) {
        for (String w : words) dictionary.add(w.toLowerCase());
    }

    // Instant spell-check -> O(1) expected time per typed word
    static boolean isCorrect(String word) {
        String w = normalise(word);
        return !w.isEmpty() && dictionary.contains(w);
    }

    // 1-edit autocorrect: checks 26 * L candidates, each in O(1)
    static List<String> suggestCorrections(String word) {
        List<String> suggestions = new ArrayList<>();
        char[] chars = normalise(word).toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char orig = chars[i];
            for (char c = 'a'; c <= 'z'; c++) {
                if (c == orig) continue;
                chars[i] = c;
                String candidate = new String(chars);
                if (dictionary.contains(candidate)) suggestions.add(candidate);
            }
            chars[i] = orig;
        }
        return suggestions;
    }

    public static void main(String[] args) {
        // Step 5. Benchmark: n misspelled queries, n doubling
        for (int n = 2500; n <= 20000; n *= 2) {
            String[] dict = new String[n];
            for (int i = 0; i < n; i++) dict[i] = "word" + i;
            ops = 0;
            for (int q = 0; q < n; q++) isWordValidBrute(dict, "zz" + q);
            long nLogN = (long) (n * Math.log(n) / Math.log(2));
            System.out.println(n + " | " + ops + " | " + nLogN + " | " + n);
        }

        // Correctness: edge cases + 1,000-word cross-check vs. brute force
        String[] words = {"data", "algorithm", "java", "stack", "queue", "hash"};
        dictionary.clear(); 
        loadDictionary(words);
        String[] sorted = words.clone(); 
        Arrays.sort(sorted);

        boolean ok = !isCorrect("") && !isCorrect(null) && isCorrect("DATA")
                  && isCorrect("algorithm.") && isCorrect(" Data ");

        Random rnd = new Random(1);
        for (int t = 0; t < 1000; t++) {
            String w = rnd.nextBoolean() ? words[rnd.nextInt(words.length)] : "x" + t;
            ok &= isCorrect(w) == isWordValidBrute(words, w)
               && isCorrect(w) == isWordValidBinary(sorted, w);
        }
        System.out.println("Verified: " + ok + " | " + suggestCorrections("jaba"));
    }
}
