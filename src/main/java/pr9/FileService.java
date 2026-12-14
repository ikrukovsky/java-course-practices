package pr9;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** File operations required by practical work 9. */
public class FileService {

    /**
     * Copies a file after checking that the source exists and is a regular file.
     * An existing destination file is replaced.
     */
    public void copy(Path source, Path destination) throws IOException {
        if (source == null || !Files.exists(source) || !Files.isRegularFile(source)) {
            throw new IOException("Исходный файл не существует или не является обычным файлом: " + source);
        }
        if (destination == null) {
            throw new IOException("Путь назначения не задан");
        }

        Path parent = destination.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Counts lines, whitespace-separated words and UTF-16 code units. */
    public FileStatistics calculateStatistics(Path file) throws IOException {
        if (file == null || !Files.isRegularFile(file)) {
            throw new IOException("Файл не найден: " + file);
        }

        long lines = 0;
        long words = 0;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines++;
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    words += trimmed.split("\\s+").length;
                }
            }
        }

        long characters = Files.readString(file, StandardCharsets.UTF_8).length();
        return new FileStatistics(lines, words, characters);
    }

    /** Writes all lines matching the variant 11 email rule to outputFile. */
    public int filterEmails(Path inputFile, Path outputFile) throws IOException {
        if (inputFile == null || !Files.isRegularFile(inputFile)) {
            throw new IOException("Входной файл не найден: " + inputFile);
        }

        List<String> accepted = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(inputFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (EmailFilter.matches(line)) {
                    accepted.add(line);
                }
            }
        }

        Path parent = outputFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(outputFile, accepted, StandardCharsets.UTF_8);
        return accepted.size();
    }

    /** Lists regular files with the requested extension in one directory level. */
    public List<Path> listFilesByExtension(Path directory, String extension) throws IOException {
        if (directory == null || !Files.isDirectory(directory)) {
            throw new IOException("Каталог не найден: " + directory);
        }
        if (extension == null || !extension.startsWith(".")) {
            throw new IllegalArgumentException("Расширение должно начинаться с точки, например .txt");
        }

        List<Path> result = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory)) {
            for (Path path : stream) {
                if (Files.isRegularFile(path)
                        && path.getFileName().toString().toLowerCase().endsWith(extension.toLowerCase())) {
                    result.add(path);
                }
            }
        }
        result.sort(Comparator.comparing(path -> path.getFileName().toString().toLowerCase()));
        return result;
    }
}
