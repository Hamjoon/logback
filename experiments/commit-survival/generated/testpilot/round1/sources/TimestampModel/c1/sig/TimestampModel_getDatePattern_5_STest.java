package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link TimestampModel#getDatePattern()}.
 */
public class TimestampModel_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // Create a fresh instance – it should contain the Logback default pattern.
        TimestampModel model = new TimestampModel();

        // The default pattern defined by Logback for a <timestamp> element.
        String defaultPattern = "yyyy-MM-dd HH:mm:ss,SSS";

        // Verify that the default is as expected.
        assertThat("Default date pattern should match Logback's default",
                model.getDatePattern(), Matchers.equalTo(defaultPattern));

        // Change the pattern via the public setter (if present) and verify the getter reflects the change.
        String customPattern = "MM/dd/yyyy HH:mm";
        model.setDatePattern(customPattern);
        assertThat("After setting a custom pattern, getDatePattern should return it",
                model.getDatePattern(), Matchers.equalTo(customPattern));
    }
}
