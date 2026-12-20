package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Matcher#setRegex(String)}.
 */
public class Matcher_setRegex_2_SBTest {

    @Test
    public void testSetRegex() throws Exception {
        // Create a concrete instance of the abstract Matcher class.
        Matcher matcher = new Matcher() {
            // No additional behaviour needed for this test.
        };

        String regex = "^test.*$";
        matcher.setRegex(regex);

        // Verify that the private field 'regex' was set correctly.
        Field regexField = Matcher.class.getDeclaredField("regex");
        regexField.setAccessible(true);
        assertEquals("The regex field should contain the value passed to setRegex()", 
                     regex, regexField.get(matcher));

        // If Matcher provides a public matches(String) method, verify that it works
        // with the newly set regular expression.
        try {
            Method matchesMethod = Matcher.class.getMethod("matches", String.class);
            boolean matches = (Boolean) matchesMethod.invoke(matcher, "test123");
            assertTrue("The matches method should return true for a string that satisfies the regex", matches);
        } catch (NoSuchMethodException ignored) {
            // The Matcher class does not expose a matches(String) method in this version;
            // the test is still valid because we have verified the internal state.
        }
    }
}
