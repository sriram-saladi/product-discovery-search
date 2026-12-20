
package com.example.demo;

import org.springframework.stereotype.Service;

@Service
public class TypoToleranceService {

    // Calculate minimum edits needed to convert one word into another
    public int calculateDistance(String word1, String word2) {

        word1 = word1.toLowerCase();
        word2 = word2.toLowerCase();

        int m = word1.length();
        int n = word2.length();

        int[][] dp = new int[m + 1][n + 1];

        // Initialize first column
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }

        // Initialize first row
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }

        // Fill the DP table
        for (int i = 1; i <= m; i++) {

            for (int j = 1; j <= n; j++) {

                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {

                    dp[i][j] = dp[i - 1][j - 1];

                } else {

                    int insert = dp[i][j - 1];
                    int delete = dp[i - 1][j];
                    int replace = dp[i - 1][j - 1];

                    dp[i][j] = 1 + Math.min(
                            insert,
                            Math.min(delete, replace)
                    );
                }
            }
        }

        return dp[m][n];
    }

public String findClosestWord(
        String input,
        java.util.Set<String> vocabulary) {

    input = input.toLowerCase();

    String closestWord = input;
    int minimumDistance = Integer.MAX_VALUE;

    for (String word : vocabulary) {

        int distance = calculateDistance(input, word);

        if (distance < minimumDistance) {
            minimumDistance = distance;
            closestWord = word;
        }
    }

    // Correct only when the difference is at most 1 edit
    if (minimumDistance <= 1) {
        return closestWord;
    }

    return input;
}

}
