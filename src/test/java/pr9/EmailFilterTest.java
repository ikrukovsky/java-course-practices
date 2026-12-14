package pr9;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EmailFilterTest {
    @Test
    void acceptsLineContainingAtAndDot() {
        assertTrue(EmailFilter.matches("ivan@example.com"));
    }

    @Test
    void rejectsLineWithoutAt() {
        assertFalse(EmailFilter.matches("ivan.example.com"));
    }

    @Test
    void rejectsLineWithoutDot() {
        assertFalse(EmailFilter.matches("ivan@examplecom"));
    }

    @Test
    void rejectsBlankLine() {
        assertFalse(EmailFilter.matches("   "));
    }
}
