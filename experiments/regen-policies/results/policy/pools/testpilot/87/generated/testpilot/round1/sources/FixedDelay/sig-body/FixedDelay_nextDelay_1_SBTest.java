package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the behavior of {@link FixedDelay#nextDelay()}.
 *
 * The method should return the current {@code nextDelay} value and then
 * replace it with {@code subsequentDelay}. Subsequent calls should keep
 * returning {@code subsequentDelay}.
 */
public class FixedDelay_nextDelay_1_SBTest {

    @Test
    public void testNextDelay() throws Exception {
        // Create an instance – the constructor arguments are irrelevant because we
        // will overwrite the internal fields via reflection.
        FixedDelay fd = new FixedDelay(0L);

        // Use reflection to set the private fields to known values.
        Field nextDelayField = FixedDelay.class.getDeclaredField("nextDelay");
        nextDelayField.setAccessible(true);
        nextDelayField.setLong(fd, 5L);

        Field subsequentDelayField = FixedDelay.class.getDeclaredField("subsequentDelay");
        subsequentDelayField.setAccessible(true);
        subsequentDelayField.setLong(fd, 10L);

        // First invocation should return the original nextDelay (5) and then
        // replace it with subsequentDelay (10).
        long first = fd.nextDelay();
        assertEquals("First call should return the initial nextDelay", 5L, first);

        // Second invocation should now return the subsequentDelay (10).
        long second = fd.nextDelay();
        assertEquals("Second call should return the subsequentDelay", 10L, second);

        // Further invocations should continue to return the subsequentDelay (10).
        long third = fd.nextDelay();
        assertEquals("Third call should still return the subsequentDelay", 10L, third);
    }
}
