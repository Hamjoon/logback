package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class Matcher_start_3_SBTest {

    /**
     * Tests the {@link Matcher#start()} method.
     *
     * <ul>
     *   <li>When the matcher has no name, {@code start()} must not set the started flag.</li>
     *   <li>When the matcher is correctly configured, {@code start()} must compile the pattern,
     *       set the started flag and honour the case‑sensitivity related flags.</li>
     * </ul>
     */
    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // 1) Matcher without a name – should not start
        // -------------------------------------------------
        Matcher unnamed = Mockito.spy(new SimpleMatcher(null, "abc"));
        unnamed.start();
        // the matcher must not be marked as started
        assertFalse("Matcher without a name must not be started", unnamed.isStarted());

        // -------------------------------------------------
        // 2) Properly configured matcher – should start and compile pattern
        // -------------------------------------------------
        SimpleMatcher matcher = new SimpleMatcher("myMatcher", "a.*b");
        matcher.setCaseSensitive(false);   // enable CASE_INSENSITIVE
        matcher.setCanonEq(true);          // enable CANON_EQ
        matcher.setUnicodeCase(false);      // leave UNICODE_CASE disabled
        matcher.start();

        // it must be marked as started
        assertTrue("Matcher should be started", matcher.isStarted());

        // obtain the compiled Pattern via reflection (field is protected in Matcher)
        Field patternField = Matcher.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Pattern compiled = (Pattern) patternField.get(matcher);
        assertNotNull("Pattern must be compiled", compiled);

        // verify that the flags correspond to the configuration
        int flags = compiled.flags();
        assertTrue("CASE_INSENSITIVE flag must be set",
                (flags & Pattern.CASE_INSENSITIVE) != 0);
        assertTrue("CANON_EQ flag must be set",
                (flags & Pattern.CANON_EQ) != 0);
        assertTrue("UNICODE_CASE flag must NOT be set",
                (flags & Pattern.UNICODE_CASE) == 0);
    }

    /**
     * Minimal concrete implementation of {@link Matcher} required for testing.
     */
    private static class SimpleMatcher extends Matcher {
        SimpleMatcher(String name, String regex) {
            setName(name);
            setRegex(regex);
        }

        @Override
        public boolean evaluate(Object event) throws Exception {
            // Not needed for the start() test
            return false;
        }
    }
}
