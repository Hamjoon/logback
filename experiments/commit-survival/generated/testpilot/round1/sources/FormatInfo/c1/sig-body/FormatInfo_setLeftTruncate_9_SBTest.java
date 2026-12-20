package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_setLeftTruncate_9_SBTest {

    @Test
    public void testSetLeftTruncate() {
        // Arrange: create a FormatInfo instance with default settings
        FormatInfo formatInfo = new FormatInfo();

        // Pre‑condition: leftTruncate should be false by default
        assertThat("Default leftTruncate should be false", formatInfo.isLeftTruncate(),
                Matchers.is(false));

        // Act: enable left truncation
        formatInfo.setLeftTruncate(true);

        // Assert: leftTruncate flag is now true
        assertThat("After setting true, leftTruncate should be true", formatInfo.isLeftTruncate(),
                Matchers.is(true));

        // Act: disable left truncation again
        formatInfo.setLeftTruncate(false);

        // Assert: leftTruncate flag returns to false
        assertThat("After setting false, leftTruncate should be false", formatInfo.isLeftTruncate(),
                Matchers.is(false));
    }
}
