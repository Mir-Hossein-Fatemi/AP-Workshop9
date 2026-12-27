package wordanalyzer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WordAnalyzer {
    private static final int REQUIRED_FILE_COUNT = 20;

    public WordStatistics analyze(Path directory) throws IOException, InterruptedException {
        if (!Files.isDirectory(directory)) {
            throw new IOException("Input directory does not exist: " + directory);
        }

        List<Path> files;
        try (Stream<Path> paths = Files.list(directory)) {
            files = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString()
                            .toLowerCase(Locale.ROOT).endsWith(".txt"))
                    .sorted()
                    .collect(Collectors.toList());
        }

        if (files.size() != REQUIRED_FILE_COUNT) {
            throw new IOException("Expected 20 .txt files in " + directory
                    + ", but found " + files.size() + ".");
        }

        WordStatistics result = new WordStatistics();
        List<FileAnalyzer> workers = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        // Create exactly one thread for each input file.
        for (Path file : files) {
            FileAnalyzer worker = new FileAnalyzer(file, result);
            workers.add(worker);
            threads.add(new Thread(worker, "reader-" + file.getFileName()));
        }

        // Start all threads before waiting for any of them.
        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        // Do not report incomplete results if a file failed to load.
        for (FileAnalyzer worker : workers) {
            if (worker.getFailure() != null) {
                throw worker.getFailure();
            }
        }

        return result;
    }
}
