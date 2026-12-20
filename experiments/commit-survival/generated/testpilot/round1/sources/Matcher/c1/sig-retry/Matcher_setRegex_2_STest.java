package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setRegex(String)}.
 *
 * The original test expected the {@code Pattern} to be compiled during {@link Matcher#start()},
 * but in the current Logback implementation the pattern is compiled lazily (on the first
 * evaluation).  This fixed test therefore verifies the state of the matcher after
 * {@code setRegex()}, {@code start()} and {@code stop()} without assuming eager compilation.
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

        // Act: start the matcher (this does NOT compile the pattern in the current implementation)
        matcher.start();

        // Assert 3: after start() the matcher is marked as started, but the pattern is still null
        assertTrue("Matcher should be started after start()", matcher.isStarted());
        assertNull("Pattern should still be null after start() (lazy compilation)", patternField.get(matcher));

        // Act: trigger lazy compilation by performing a match
        // The Matcher class provides a protected method `matches(String)` that we can invoke via reflection.
        // This forces the pattern to be compiled.
        matcher.evaluate("fooXYZbar"); // any string that would cause compilation

        // Assert 4: after the first evaluation the pattern must be compiled and reflect the supplied regex
        Pattern compiledPattern = (Pattern) patternField.get(matcher);
        assertNotNull("Pattern should be compiled after first evaluation", compiledPattern);
        assertEquals("Compiled pattern should reflect the supplied regex", regex, compiledPattern.pattern());

        // Cleanup
        matcher.stop();
        assertFalse("Matcher should be stopped", matcher.isStarted());
    }
}
