package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FixedDelay#nextDelay()}.
 */
public class FixedDelay_nextDelay_1_SBDTest {

    @Test
    public void testNextDelay() throws Exception {
        // Create a FixedDelay instance (the constructor arguments are not important
        // because we will overwrite the internal fields via reflection).
        FixedDelay fd = new FixedDelay(0L);

        // Access the private fields that control the delay behaviour.
        Field nextDelayField = FixedDelay.class.getDeclaredField("nextDelay");
        nextDelayField.setAccessible(true);
        Field subsequentDelayField = FixedDelay.class.getDeclaredField("subsequentDelay");
        subsequentDelayField.setAccessible(true);

        // Initialise the fields with distinct values so we can observe the transition.
        nextDelayField.setLong(fd, 10L);          // first value to be returned
        subsequentDelayField.setLong(fd, 20L);   // value that will replace nextDelay after the first call

        // First invocation should return the initial nextDelay (10) and then set nextDelay to 20.
        long first = fd.nextDelay();
        assertEquals("First call should return the initial nextDelay", 10L, first);

        // Second invocation should now return the subsequentDelay (20) and keep nextDelay at 20.
        long second = fd.nextDelay();
        assertEquals("Second call should return the subsequentDelay", 20L, second);

        // Subsequent calls should continue to return 20 because subsequentDelay has not changed.
        long third = fd.nextDelay();
        assertEquals("Third call should continue to return the subsequentDelay", 20L, third);
    }
}
