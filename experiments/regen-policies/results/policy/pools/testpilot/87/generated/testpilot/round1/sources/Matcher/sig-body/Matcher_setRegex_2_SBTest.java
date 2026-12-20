package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.regex.Pattern;

/**
 * Tests for {@link Matcher#setRegex(String)}.
 */
public class Matcher_setRegex_2_SBTest {

    @Test
    public void testSetRegex() throws Exception {
        // Create a minimal concrete Matcher implementation.
        Matcher matcher = new Matcher() {
            @Override
            public boolean evaluate(Object event) {
                // No real evaluation needed for this test.
                return false;
            }
        };

        // Access the private 'regex' field via reflection.
        Field regexField = Matcher.class.getDeclaredField("regex");
        regexField.setAccessible(true);

        // Initially the regex should be null.
        assertNull("Regex should be null before setRegex()", regexField.get(matcher));

        // Set a regex and verify the field is updated.
        String firstRegex = "foo.*";
        matcher.setRegex(firstRegex);
        assertEquals("Regex field should contain the value set by setRegex()", firstRegex,
                regexField.get(matcher));

        // Start the matcher so that the pattern is compiled.
        matcher.start();

        // Access the compiled Pattern.
        Field patternField = Matcher.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Pattern compiledPattern = (Pattern) patternField.get(matcher);
        assertNotNull("Pattern should be compiled after start()", compiledPattern);
        assertEquals("Compiled pattern should match the regex that was set", firstRegex,
                compiledPattern.pattern());

        // Change the regex to a different value.
        String secondRegex = "bar";
        matcher.setRegex(secondRegex);
        assertEquals("Regex field should reflect the new value after setRegex()", secondRegex,
                regexField.get(matcher));

        // Restart the matcher to re‑compile the pattern.
        matcher.stop();   // ensure a clean restart
        matcher.start();

        Pattern recompiledPattern = (Pattern) patternField.get(matcher);
        assertNotNull("Pattern should be re‑compiled after changing regex and restarting", recompiledPattern);
        assertEquals("Re‑compiled pattern should reflect the new regex", secondRegex,
                recompiledPattern.pattern());
    }
}
