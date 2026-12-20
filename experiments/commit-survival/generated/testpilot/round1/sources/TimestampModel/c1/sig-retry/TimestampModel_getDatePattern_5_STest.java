package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TimestampModel#getDatePattern()}.
 */
public class TimestampModel_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // Create a fresh instance – by default the date pattern is not set (null).
        TimestampModel model = new TimestampModel();

        // Verify that the default is null (Logback does not assign a default pattern
        // until the configuration element provides one).
        assertThat("Default date pattern should be null when not configured",
                model.getDatePattern(), Matchers.nullValue());

        // Change the pattern via the public setter and verify the getter reflects the change.
        String customPattern = "MM/dd/yyyy HH:mm";
        model.setDatePattern(customPattern);
        assertThat("After setting a custom pattern, getDatePattern should return it",
                model.getDatePattern(), Matchers.equalTo(customPattern));
    }
}
