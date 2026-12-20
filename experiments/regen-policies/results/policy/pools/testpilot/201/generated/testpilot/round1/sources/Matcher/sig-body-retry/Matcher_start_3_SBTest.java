package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.matches;

public class Matcher_start_3_SBTest {

    @Test
    public void testStart() throws Exception {
        // ---------- successful start ----------
        Matcher matcher = new Matcher();
        matcher.setName("myMatcher");
        matcher.setRegex("a*b");
        matcher.setCaseSensitive(false);   // should add CASE_INSENSITIVE flag
        matcher.setCanonEq(true);          // should add CANON_EQ flag
        matcher.setUnicodeCase(true);      // should add UNICODE_CASE flag

        matcher.start();

        // Matcher should be marked as started
        assertTrue("Matcher should be started", matcher.isStarted());

        // Use reflection to obtain the compiled Pattern (the field is not public)
        Field patternField = Matcher.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Pattern pattern = (Pattern) patternField.get(matcher);

        // Pattern must be compiled and contain the expected flags
        assertNotNull("Compiled pattern must not be null", pattern);
        int flags = pattern.flags();
        assertTrue("CASE_INSENSITIVE flag must be set",
                (flags & Pattern.CASE_INSENSITIVE) != 0);
        assertTrue("CANON_EQ flag must be set",
                (flags & Pattern.CANON_EQ) != 0);
        assertTrue("UNICODE_CASE flag must be set",
                (flags & Pattern.UNICODE_CASE) != 0);

        // ---------- error case: missing name ----------
        Matcher matcherWithoutName = Mockito.spy(new Matcher());
        matcherWithoutName.setRegex(".*"); // valid regex, but name is left null

        matcherWithoutName.start();

        // start should not have succeeded
        assertFalse("Matcher without a name must not be started", matcherWithoutName.isStarted());

        // verify that an appropriate error was logged
        Mockito.verify(matcherWithoutName).addError(matches("All Matcher objects must be named"));
    }
}
