package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link FormatInfo#isLeftTruncate()}.
 */
public class FormatInfo_isLeftTruncate_8_SBTest {

    @Test
    public void testIsLeftTruncate() {
        // Create a FormatInfo with default settings.
        FormatInfo fi = new FormatInfo();

        // By default leftTruncate should be true (as per current implementation).
        assertThat("Default leftTruncate should be true", fi.isLeftTruncate(), is(true));

        // Enable left truncation explicitly.
        fi.setLeftTruncate(true);
        assertThat("After setting true, leftTruncate should be true", fi.isLeftTruncate(), is(true));

        // Disable left truncation.
        fi.setLeftTruncate(false);
        assertThat("After resetting to false, leftTruncate should be false", fi.isLeftTruncate(), is(false));
    }
}
