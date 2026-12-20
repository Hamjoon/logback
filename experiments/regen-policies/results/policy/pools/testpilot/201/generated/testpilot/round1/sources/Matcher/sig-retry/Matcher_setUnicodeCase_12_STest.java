package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setUnicodeCase(boolean)}.
 */
public class Matcher_setUnicodeCase_12_STest {

    @Test
    public void testSetUnicodeCase() throws Exception {
        // Greek small sigma (U+03C3) and capital sigma (U+03A3)
        final String lowerSigma = "\u03C3";
        final String upperSigma = "\u03A3";

        Matcher matcher = new Matcher();

        // configure matcher: case‑insensitive but *without* Unicode case support
        matcher.setRegex(lowerSigma);
        matcher.setCaseSensitive(false);
        matcher.start();

        // internal flag should be false initially
        Field unicodeFlag = Matcher.class.getDeclaredField("unicodeCase");
        unicodeFlag.setAccessible(true);
        assertFalse("unicodeCase should be false before calling setUnicodeCase",
                (Boolean) unicodeFlag.get(matcher));

        // Without UNICODE_CASE the capital Greek sigma should NOT match
        assertFalse("Capital sigma must not match without Unicode case flag",
                matcher.matches(upperSigma));

        matcher.stop();

        // enable Unicode case handling
        matcher.setUnicodeCase(true);
        // internal flag must now be true
        assertTrue("unicodeCase should be true after calling setUnicodeCase(true)",
                (Boolean) unicodeFlag.get(matcher));

        // re‑apply the pattern (Matcher clears the compiled pattern on stop)
        matcher.setRegex(lowerSigma);
        // restart matcher so the pattern is re‑compiled with the new flag
        matcher.start();

        // With UNICODE_CASE the capital Greek sigma should match the lower‑case pattern
        assertTrue("Capital sigma must match when Unicode case flag is enabled",
                matcher.matches(upperSigma));

        matcher.stop();
    }
}
