package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setRegex(String)}.
 */
public class Matcher_setRegex_2_SBTest {

    @Test
    public void testSetRegex() throws Exception {
        // create a Matcher instance
        Matcher matcher = new Matcher();

        // set a regular expression
        String regex = "test.*";
        matcher.setRegex(regex);

        // verify that the private field "regex" now holds the supplied value
        Field regexField = Matcher.class.getDeclaredField("regex");
        regexField.setAccessible(true);
        String actualRegex = (String) regexField.get(matcher);
        assertEquals("The regex field should be set to the supplied value", regex, actualRegex);

        // start the matcher so that the pattern is compiled
        matcher.start();

        // verify that the matcher works with the newly set pattern
        // (Matcher provides a public matches(String) method that uses the compiled pattern)
        assertTrue("String that matches the pattern should return true", matcher.matches("test123"));
        assertFalse("String that does not match the pattern should return false", matcher.matches("foo"));
    }
}
