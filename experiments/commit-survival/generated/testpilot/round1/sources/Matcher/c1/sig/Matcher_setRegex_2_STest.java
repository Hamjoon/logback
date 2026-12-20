package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.regex.Pattern;

/**
 * Tests for {@link Matcher#setRegex(String)}.
 */
public class Matcher_setRegex_2_STest {

    @Test
    public void testSetRegex() throws Exception {
        // Arrange: create a Matcher instance
        Matcher matcher = new Matcher();

        // Act: set a regular expression
        String regex = "foo.*bar";
        matcher.setRegex(regex);

        // Assert 1: the private field 'regex' must contain the value we set
        Field regexField = Matcher.class.getDeclaredField("regex");
        regexField.setAccessible(true);
        String actualRegex = (String) regexField.get(matcher);
        assertEquals("The regex field should be set to the supplied value", regex, actualRegex);

        // Assert 2: before start() the compiled pattern should be null
        Field patternField = Matcher.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertNull("Pattern should be null before start()", patternField.get(matcher));

        // Act: start the matcher (this compiles the pattern)
        matcher.start();

        // Assert 3: after start() the pattern must be compiled and match the regex string
        Pattern compiledPattern = (Pattern) patternField.get(matcher);
        assertNotNull("Pattern should be compiled after start()", compiledPattern);
        assertEquals("Compiled pattern should reflect the supplied regex", regex, compiledPattern.pattern());

        // Cleanup
        matcher.stop();
        assertFalse("Matcher should be stopped", matcher.isStarted());
    }
}
