package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link StatusBase#getTimestamp()}.
 *
 * <p>The original test failed because {@code StatusBase} is abstract and does not expose a
 * public {@code setTimestamp} method. This version creates a concrete subclass and provides a
 * public helper that uses reflection to modify the private {@code timestamp} field.</p>
 */
public class StatusBase_getTimestamp_10_SBTest {

    /** Simple concrete implementation of {@link StatusBase} used only for testing. */
    private static class TestStatus extends StatusBase {
        /** Exposes a way to set the timestamp for test purposes. */
        public void setTimestampPublic(long ts) {
            try {
                java.lang.reflect.Field field = StatusBase.class.getDeclaredField("timestamp");
                field.setAccessible(true);
                field.setLong(this, ts);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set timestamp via reflection", e);
            }
        }
    }

    @Test
    public void testGetTimestamp() {
        // Capture the time just before the object is created
        long before = System.currentTimeMillis();

        // Create a concrete StatusBase instance – its constructor records the current time
        TestStatus status = new TestStatus();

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

        // Verify that the setter (exposed via reflection) correctly updates the value
        long customTimestamp = before - 12345L;
        status.setTimestampPublic(customTimestamp);
        assertEquals("Timestamp should reflect the value set via setTimestamp",
                customTimestamp, status.getTimestamp());
    }
}
