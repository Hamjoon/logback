package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FormatInfo_setLeftTruncate_9_SBTest {

    @Test
    public void testSetLeftTruncate() {
        // Arrange: create a FormatInfo instance with default settings
        FormatInfo formatInfo = new FormatInfo();

        // Pre‑condition: leftTruncate should be true by default (as per current implementation)
        assertThat("Default leftTruncate should be true", formatInfo.isLeftTruncate(),
                Matchers.is(true));

        // Act: enable left truncation (no state change expected)
        formatInfo.setLeftTruncate(true);

        // Assert: leftTruncate flag remains true
        assertThat("After setting true, leftTruncate should be true", formatInfo.isLeftTruncate(),
                Matchers.is(true));

        // Act: disable left truncation
        formatInfo.setLeftTruncate(false);

        // Assert: leftTruncate flag returns to false
        assertThat("After setting false, leftTruncate should be false", formatInfo.isLeftTruncate(),
                Matchers.is(false));
    }
}
