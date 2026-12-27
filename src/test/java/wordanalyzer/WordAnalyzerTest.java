package wordanalyzer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

// Standalone tests: run this class directly (no test library needed).
public class WordAnalyzerTest {
    public static void main(String[] args) throws Exception {
        testStatistics();
        Path directory = Files.createTempDirectory("word-analyzer-test");
        try {
            testParallelAnalysis(directory);
            testEmptyFiles(directory);
            testMissingFile(directory);
            System.out.println("All tests passed.");
        } finally {
            try (Stream<Path> paths = Files.walk(directory)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private static void testStatistics() {
        WordStatistics statistics = new WordStatistics();
        statistics.addWord("cat");
        statistics.addWord("cat");
        statistics.addWord("elephant");
        statistics.addWord("a");
        check(statistics.getUniqueWordCount() == 3, "unique count");
        check(statistics.getWordCount() == 4, "total count");
        check("elephant".equals(statistics.getLongestWord()), "longest");
        check("a".equals(statistics.getShortestWord()), "shortest");
        check(statistics.getAverageLength() == 3.75, "average includes duplicates");
    }

    private static void testParallelAnalysis(Path directory) throws Exception {
        for (int i = 0; i < 20; i++) {
            String content = i % 2 == 0 ? "cat\ncat\nelephant\na\n\n"
                    : "dog\nmountain\nb\n";
            Files.writeString(directory.resolve("file" + i + ".txt"),
                    content, StandardCharsets.UTF_8);
        }

        // Run repeatedly to check that different completion orders give the same result.
        for (int i = 0; i < 25; i++) {
            WordStatistics result = new WordAnalyzer().analyze(directory);
            check(result.getUniqueWordCount() == 6, "global unique count");
            check(result.getWordCount() == 70, "global total count");
            check("elephant".equals(result.getLongestWord()), "longest tie");
            check("a".equals(result.getShortestWord()), "shortest tie");
            check(Math.abs(result.getAverageLength() - 270.0 / 70) < 1e-10,
                    "global average");
        }
    }

    private static void testEmptyFiles(Path directory) throws Exception {
        for (int i = 0; i < 20; i++) {
            Files.writeString(directory.resolve("file" + i + ".txt"), "\n  \n");
        }
        WordStatistics result = new WordAnalyzer().analyze(directory);
        check(result.getUniqueWordCount() == 0, "empty unique count");
        check(result.getWordCount() == 0, "empty total count");
        check(result.getLongestWord() == null, "empty longest");
        check(result.getShortestWord() == null, "empty shortest");
        check(result.getAverageLength() == 0.0, "empty average");
    }

    private static void testMissingFile(Path directory) throws Exception {
        Files.delete(directory.resolve("file0.txt"));
        try {
            new WordAnalyzer().analyze(directory);
            throw new AssertionError("Expected an error for 19 files");
        } catch (IOException expected) {
            check(expected.getMessage().contains("found 19"), "missing file message");
        }
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Failed: " + description);
        }
    }
}
