package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link CharSequenceToRegexMapper#toRegex(CharSequenceState)}.
 * Covers several distinct branches of the switch statement in a single test method.
 */
public class CharSequenceToRegexMapper_toRegex_1_SBTest {

    /**
     * Helper that creates a {@code CharSequenceState} instance via reflection
     * and sets its {@code c} and {@code occurrences} fields.
     */
    private CharSequenceToRegexMapper.CharSequenceState state(char c, int occurrences) throws Exception {
        // CharSequenceState is a static inner class of CharSequenceToRegexMapper
        Class<?> stateClass = CharSequenceToRegexMapper.CharSequenceState.class;
        Constructor<?> ctor = stateClass.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();

        Field cField = stateClass.getDeclaredField("c");
        cField.setAccessible(true);
        cField.setChar(instance, c);

        Field occField = stateClass.getDeclaredField("occurrences");
        occField.setAccessible(true);
        occField.setInt(instance, occurrences);

        return (CharSequenceToRegexMapper.CharSequenceState) instance;
    }

    @Test
    public void testToRegex() throws Exception {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // 1. Simple wildcard cases: 'G' and 'z' should both return ".*"
        assertThat(mapper.toRegex(state('G', 1)), is(".*"));
        assertThat(mapper.toRegex(state('z', 5)), is(".*"));

        // 2. Literal dot should be escaped
        assertThat(mapper.toRegex(state('.', 1)), is("\\."));

        // 3. Single quote with a single occurrence returns empty string
        assertThat(mapper.toRegex(state('\'', 1)), is(""));

        // 4. Default branch – single occurrence returns the character itself
        assertThat(mapper.toRegex(state('x', 1)), is("x"));
        //    – multiple occurrences return the quantifier form
        assertThat(mapper.toRegex(state('x', 3)), is("x{3}"));

        // 5. Backslash should trigger IllegalStateException
        try {
            mapper.toRegex(state('\\', 1));
            fail("Expected IllegalStateException for backslash character");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Forward slashes are not allowed"));
        }

        // 6. Too many single quotes should also trigger IllegalStateException
        try {
            mapper.toRegex(state('\'', 2));
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many single quotes"));
        }
    }
}
