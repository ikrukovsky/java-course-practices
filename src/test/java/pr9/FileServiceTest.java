package pr9;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileServiceTest {
    @TempDir
    Path tempDir;

    private final FileService service = new FileService();

    @Test
    void calculatesFileStatistics() throws Exception {
        Path file = tempDir.resolve("sample.txt");
        Files.writeString(file, "one two\nthree\n", java.nio.charset.StandardCharsets.UTF_8);

        FileStatistics result = service.calculateStatistics(file);

        assertEquals(2, result.lines());
        assertEquals(3, result.words());
        assertEquals(14, result.characters());
    }

    @Test
    void copiesExistingFile() throws Exception {
        Path source = tempDir.resolve("source.txt");
        Path destination = tempDir.resolve("copy.txt");
        Files.writeString(source, "sample");

        service.copy(source, destination);

        assertTrue(Files.exists(destination));
        assertEquals("sample", Files.readString(destination));
    }

    @Test
    void filtersMatchingEmailLines() throws Exception {
        Path source = tempDir.resolve("emails.txt");
        Path output = tempDir.resolve("output.txt");
        Files.write(source, List.of("ivan@example.com", "wrong-address", "a@b.org"));

        int count = service.filterEmails(source, output);

        assertEquals(2, count);
        assertEquals(List.of("ivan@example.com", "a@b.org"), Files.readAllLines(output));
    }

    @Test
    void listsOnlyFilesWithRequestedExtension() throws Exception {
        Files.writeString(tempDir.resolve("a.txt"), "a");
        Files.writeString(tempDir.resolve("b.csv"), "b");
        Files.createDirectory(tempDir.resolve("nested.txt"));

        List<Path> result = service.listFilesByExtension(tempDir, ".txt");

        assertEquals(1, result.size());
        assertEquals("a.txt", result.get(0).getFileName().toString());
        assertFalse(Files.isDirectory(result.get(0)));
    }
}
