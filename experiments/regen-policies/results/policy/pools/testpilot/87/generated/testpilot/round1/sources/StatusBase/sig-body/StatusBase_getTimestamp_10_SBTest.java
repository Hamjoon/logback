package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StatusBase_getTimestamp_10_SBTest {

    @Test
    public void testGetTimestamp() {
        // Capture the time just before the object is created
        long before = System.currentTimeMillis();

        // Create a StatusBase instance – its constructor records the current time
        StatusBase status = new StatusBase();

        // Retrieve the timestamp recorded by the instance
        long timestamp = status.getTimestamp();

        // Capture the time just after the call
        long after = System.currentTimeMillis();

        // The timestamp must lie between the two captured moments
        assertThat("Timestamp should be set to the creation time",
                timestamp,
                Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(before),
                        Matchers.lessThanOrEqualTo(after)));

        // Verify that the setter (if used) correctly updates the value
        long customTimestamp = before - 12345L;
        status.setTimestamp(customTimestamp);
        assertEquals("Timestamp should reflect the value set via setTimestamp",
                customTimestamp, status.getTimestamp());
    }
}
