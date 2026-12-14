package pr9;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Entry point for practical work 9, variant 11. */
public class Main {
    public static void main(String[] args) {
        Path input = Path.of("data", "v11", "emails.txt");
        Path output = Path.of("output.txt");
        Path copy = Path.of("data", "v11", "emails-copy.txt");
        FileService service = new FileService();

        System.out.println("Практическая работа № 9. Работа с файлами (вариант 11)");
        try {
            System.out.println("\n1. Копирование файла:");
            service.copy(input, copy);
            System.out.println("Файл скопирован: " + copy);

            System.out.println("\n2. Статистика исходного файла:");
            FileStatistics statistics = service.calculateStatistics(input);
            System.out.println(statistics);

            System.out.println("\n3. Фильтрация строк (содержат '@' и '.'):");
            int count = service.filterEmails(input, output);
            System.out.println("Подходящих строк: " + count);
            System.out.println("Результат записан в: " + output);

            System.out.println("\n4. Файлы с расширением .txt в каталоге data/v11:");
            List<Path> textFiles = service.listFilesByExtension(Path.of("data", "v11"), ".txt");
            for (Path file : textFiles) {
                System.out.println(file.getFileName());
            }
            if (textFiles.isEmpty()) {
                System.out.println("Текстовые файлы не найдены.");
            }
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Ошибка выполнения: " + exception.getMessage());
        }
    }
}
