package wordanalyzer;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileAnalyzer implements Runnable {
    private final Path file;
    private final WordStatistics sharedStatistics;
    private IOException failure;

    public FileAnalyzer(Path file, WordStatistics sharedStatistics) {
        this.file = file;
        this.sharedStatistics = sharedStatistics;
    }

    @Override
    public void run() {
        WordStatistics local = new WordStatistics();

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                String word = line.strip();
                if (!word.isEmpty()) {
                    local.addWord(word);
                }
            }
        } catch (IOException e) {
            failure = new IOException("Unable to read " + file, e);
            return;
        }

        // Reading happens in parallel; only merging needs a lock.
        sharedStatistics.merge(local);
    }

    public IOException getFailure() {
        return failure;
    }
}
