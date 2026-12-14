package pr9;

/** Statistics for a text file. */
public record FileStatistics(long lines, long words, long characters) {
    @Override
    public String toString() {
        return "Строк: " + lines + ", слов: " + words + ", символов: " + characters;
    }
}
