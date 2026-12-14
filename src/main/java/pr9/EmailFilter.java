package pr9;

/** Filter for variant 11: a line must contain both '@' and '.'. */
public final class EmailFilter {
    private EmailFilter() {
    }

    public static boolean matches(String line) {
        if (line == null) {
            return false;
        }
        String value = line.trim();
        return !value.isEmpty() && value.contains("@") && value.contains(".");
    }
}
