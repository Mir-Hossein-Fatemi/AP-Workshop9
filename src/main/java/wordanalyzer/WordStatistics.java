package wordanalyzer;

import java.util.HashSet;
import java.util.Set;

public class WordStatistics {
    private final Set<String> uniqueWords = new HashSet<>();
    private long wordCount;
    private long totalLength;
    private String longestWord;
    private String shortestWord;

    // Each worker calls this only on its own local statistics object.
    public void addWord(String word) {
        uniqueWords.add(word);
        wordCount++;
        totalLength += word.length();
        updateLongest(word);
        updateShortest(word);
    }

    private void updateLongest(String word) {
        if (longestWord == null || word.length() > longestWord.length()
                || (word.length() == longestWord.length()
                && word.compareTo(longestWord) < 0)) {
            longestWord = word;
        }
    }

    private void updateShortest(String word) {
        if (shortestWord == null || word.length() < shortestWord.length()
                || (word.length() == shortestWord.length()
                && word.compareTo(shortestWord) < 0)) {
            shortestWord = word;
        }
    }

    // Only one worker at a time can merge into the shared result.
    public synchronized void merge(WordStatistics local) {
        uniqueWords.addAll(local.uniqueWords);
        wordCount += local.wordCount;
        totalLength += local.totalLength;

        if (local.longestWord != null) {
            updateLongest(local.longestWord);
        }
        if (local.shortestWord != null) {
            updateShortest(local.shortestWord);
        }
    }

    public int getUniqueWordCount() {
        return uniqueWords.size();
    }

    public long getWordCount() {
        return wordCount;
    }

    public String getLongestWord() {
        return longestWord;
    }

    public String getShortestWord() {
        return shortestWord;
    }

    public double getAverageLength() {
        if (wordCount == 0) {
            return 0.0;
        }
        return (double) totalLength / wordCount;
    }
}
