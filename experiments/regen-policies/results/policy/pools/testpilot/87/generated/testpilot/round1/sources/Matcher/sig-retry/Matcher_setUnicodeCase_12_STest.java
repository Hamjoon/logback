package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class Matcher_setUnicodeCase_12_STest {

    /**
     * Verify that {@link Matcher#setUnicodeCase(boolean)} correctly toggles the
     * {@link Pattern#UNICODE_CASE} flag on the compiled regular expression.
     */
    @Test
    public void testSetUnicodeCase() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete Matcher (Matcher is abstract) with a dummy
        //    implementation of the abstract {@code matches} method.
        // -----------------------------------------------------------------
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // dummy implementation – not used in this test
                return false;
            }
        };

        // -----------------------------------------------------------------
        // 2. Initialise the matcher with a simple pattern.  At this point
        //    unicodeCase is false, so the compiled pattern must NOT contain
        //    the UNICODE_CASE flag.
        // -----------------------------------------------------------------
        matcher.setExpression("a");               // use the correct API
        Pattern compiledBefore = getCompiledPattern(matcher);
        int flagsBefore = compiledBefore.flags();
        assertFalse("UNICODE_CASE flag should be absent before calling setUnicodeCase(true)",
                (flagsBefore & Pattern.UNICODE_CASE) != 0);

        // -----------------------------------------------------------------
        // 3. Enable Unicode case handling.
        // -----------------------------------------------------------------
        matcher.setUnicodeCase(true);
        Pattern compiledAfterEnable = getCompiledPattern(matcher);
        int flagsAfterEnable = compiledAfterEnable.flags();
        assertTrue("UNICODE_CASE flag should be present after calling setUnicodeCase(true)",
                (flagsAfterEnable & Pattern.UNICODE_CASE) != 0);

        // -----------------------------------------------------------------
        // 4. Disable Unicode case handling again and verify the flag disappears.
        // -----------------------------------------------------------------
        matcher.setUnicodeCase(false);
        Pattern compiledAfterDisable = getCompiledPattern(matcher);
        int flagsAfterDisable = compiledAfterDisable.flags();
        assertFalse("UNICODE_CASE flag should be absent after calling setUnicodeCase(false)",
                (flagsAfterDisable & Pattern.UNICODE_CASE) != 0);
    }

    /**
     * Helper that uses reflection to obtain the {@code Pattern} instance
     * compiled inside a {@link Matcher}.  The field is named {@code pattern}
     * in the Logback source.
     */
    private static Pattern getCompiledPattern(Matcher<?> matcher) throws Exception {
        Field patternField = Matcher.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        return (Pattern) patternField.get(matcher);
    }
}
