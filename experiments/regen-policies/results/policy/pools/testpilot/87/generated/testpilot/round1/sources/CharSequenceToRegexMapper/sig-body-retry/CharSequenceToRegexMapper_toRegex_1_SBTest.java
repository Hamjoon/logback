package ch.qos.logback.core.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_toRegex_1_SBTest {

    /**
     * Helper that creates an instance of the (possibly non‑public) inner
     * {@code CharSequenceToRegexMapper.CharSequenceState} class, populates its
     * fields and invokes {@code CharSequenceToRegexMapper.toRegex(state)} via
     * reflection.
     */
    private String invokeToRegex(CharSequenceToRegexMapper mapper, char c, int occurrences) throws Exception {
        // Load the inner class (its name is always this, even if it is private)
        Class<?> stateClass = Class.forName(
                "ch.qos.logback.core.util.CharSequenceToRegexMapper$CharSequenceState");

        // Create a fresh instance
        Object state = stateClass.getDeclaredConstructor().newInstance();

        // Set the 'c' field
        Field cField = stateClass.getDeclaredField("c");
        cField.setAccessible(true);
        cField.setChar(state, c);

        // Set the 'occurrences' field
        Field occField = stateClass.getDeclaredField("occurrences");
        occField.setAccessible(true);
        occField.setInt(state, occurrences);

        // Locate the toRegex method that accepts the inner‑class type
        Method toRegexMethod = mapper.getClass().getMethod("toRegex", stateClass);

        // Invoke and return the result
        return (String) toRegexMethod.invoke(mapper, state);
    }

    @Test
    public void testToRegex() throws Exception {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // case 'G' or 'z' -> ".*"
        assertEquals(".*", invokeToRegex(mapper, 'G', 5));

        // default case, single occurrence -> literal character
        assertEquals("x", invokeToRegex(mapper, 'x', 1));

        // default case, multiple occurrences -> quantifier
        assertEquals("x{3}", invokeToRegex(mapper, 'x', 3));

        // literal dot must be escaped
        assertEquals("\\.", invokeToRegex(mapper, '.', 1));

        // backslash should throw IllegalStateException
        try {
            invokeToRegex(mapper, '\\', 1);
            fail("Expected IllegalStateException for backslash");
        } catch (Exception e) {
            Throwable cause = e.getCause();               // reflection wraps the original exception
            assertTrue(cause instanceof IllegalStateException);
            assertEquals("Forward slashes are not allowed", cause.getMessage());
        }

        // single quote with one occurrence returns empty string
        assertEquals("", invokeToRegex(mapper, '\'', 1));

        // single quote with more than one occurrence throws IllegalStateException
        try {
            invokeToRegex(mapper, '\'', 2);
            fail("Expected IllegalStateException for too many single quotes");
        } catch (Exception e) {
            Throwable cause = e.getCause();
            assertTrue(cause instanceof IllegalStateException);
            assertEquals("Too many single quotes", cause.getMessage());
        }

        // timezone offset pattern
        assertEquals("(\\+|-)\\d{4}", invokeToRegex(mapper, 'Z', 1));

        // numeric year with two occurrences -> \\d{2}
        assertEquals("\\d{2}", invokeToRegex(mapper, 'y', 2));

        // numeric year with one occurrence -> \\d
        assertEquals("\\d", invokeToRegex(mapper, 'y', 1));
    }
}
