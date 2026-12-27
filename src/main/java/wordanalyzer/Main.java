package wordanalyzer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        Path directory = args.length == 0 ? Path.of("assets") : Path.of(args[0]);

        try {
            WordStatistics result = new WordAnalyzer().analyze(directory);

            System.out.println("========== Word Analyzer ==========");
            System.out.println("Unique words: " + result.getUniqueWordCount());
            printWord("Longest word", result.getLongestWord());
            printWord("Shortest word", result.getShortestWord());
            System.out.printf(Locale.ROOT, "Average word length: %.4f%n",
                    result.getAverageLength());
            System.out.println("===================================");
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Analysis was interrupted.");
            System.exit(1);
        }
    }

    private static void printWord(String label, String word) {
        if (word == null) {
            System.out.println(label + ": N/A");
        } else {
            System.out.println(label + ": " + word + " (length: " + word.length() + ")");
        }
    }
}
