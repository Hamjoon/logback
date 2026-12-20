package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Tests for {@link CharSequenceToRegexMapper#toRegex(Object)}.
 * The original test referenced the inner class {@code CharSequenceState} directly,
 * which is private in the production code and therefore not visible to the test
 * compilation unit.  This version creates the state object via reflection and
 * invokes {@code toRegex} reflectively, unwrapping any {@link InvocationTargetException}
 * that may be thrown.
 */
public class CharSequenceToRegexMapper_toRegex_1_SBTest {

    /**
     * Creates an instance of the private static inner class
     * {@code CharSequenceToRegexMapper.CharSequenceState} and sets its
     * {@code c} and {@code occurrences} fields.
     */
    private Object state(char c, int occurrences) throws Exception {
        // Load the private inner class via its binary name.
        Class<?> stateClass = Class.forName(
                "ch.qos.logback.core.util.CharSequenceToRegexMapper$CharSequenceState");

        // The class has a no‑arg constructor (private), make it accessible.
        Constructor<?> ctor = stateClass.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();

        // Set the 'c' field.
        Field cField = stateClass.getDeclaredField("c");
        cField.setAccessible(true);
        cField.setChar(instance, c);

        // Set the 'occurrences' field.
        Field occField = stateClass.getDeclaredField("occurrences");
        occField.setAccessible(true);
        occField.setInt(instance, occurrences);

        return instance;
    }

    /**
     * Invokes {@code CharSequenceToRegexMapper.toRegex(state)} reflectively.
     * If the underlying method throws an {@link IllegalStateException},
     * it is re‑thrown directly for the test to catch.
     */
    private String toRegex(CharSequenceToRegexMapper mapper, Object state) throws Exception {
        // Load the private inner class again to obtain the correct Method object.
        Class<?> stateClass = Class.forName(
                "ch.qos.logback.core.util.CharSequenceToRegexMapper$CharSequenceState");

        Method toRegexMethod = CharSequenceToRegexMapper.class
                .getDeclaredMethod("toRegex", stateClass);
        toRegexMethod.setAccessible(true);
        try {
            return (String) toRegexMethod.invoke(mapper, state);
        } catch (InvocationTargetException ite) {
            // Unwrap the original exception (e.g., IllegalStateException)
            Throwable cause = ite.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else if (cause instanceof Error) {
                throw (Error) cause;
            } else {
                throw new Exception(cause);
            }
        }
    }

    @Test
    public void testToRegex() throws Exception {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // 1. Simple wildcard cases: 'G' and 'z' should both return ".*"
        assertThat(toRegex(mapper, state('G', 1)), is(".*"));
        assertThat(toRegex(mapper, state('z', 5)), is(".*"));

        // 2. Literal dot should be escaped
        assertThat(toRegex(mapper, state('.', 1)), is("\\."));

        // 3. Single quote with a single occurrence returns empty string
        assertThat(toRegex(mapper, state('\'', 1)), is(""));

        // 4. Default branch – single occurrence returns the character itself
        assertThat(toRegex(mapper, state('x', 1)), is("x"));
        //    – multiple occurrences return the quantifier form
        assertThat(toRegex(mapper, state('x', 3)), is("x{3}"));

        // 5. Backslash should trigger IllegalStateException
        try {
            toRegex(mapper, state('\\', 1));
            fail("Expected IllegalStateException for backslash character");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Forward slashes are not allowed"));
        }

        // 6. Too many single quotes should also trigger IllegalStateException
        try {
            toRegex(mapper, state('\'', 2));
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many single quotes"));
        }
    }
}
