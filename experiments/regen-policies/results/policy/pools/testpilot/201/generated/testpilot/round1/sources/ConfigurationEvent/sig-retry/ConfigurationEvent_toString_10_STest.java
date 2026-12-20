package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigurationEvent#toString()}.
 */
public class ConfigurationEvent_toString_10_STest {

    @Test
    public void testToString() {
        // Arrange: create a simple ConfigurationEvent instance.
        // Use the numeric type value that corresponds to START (0) and a distinctive origin string.
        int startType = 0; // START constant is not publicly exposed in this version
        ConfigurationEvent event = new ConfigurationEvent(startType, "testOrigin");

        // Act: obtain the string representation.
        String result = event.toString();

        // Assert: the result should be non‑null and contain the supplied origin
        // and the numeric type value. The exact format is implementation‑dependent,
        // so we only verify the presence of the expected fragments.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the origin", result,
                Matchers.containsString("testOrigin"));
        assertThat("toString() should contain the type value", result,
                Matchers.containsString(String.valueOf(startType)));
    }
}
