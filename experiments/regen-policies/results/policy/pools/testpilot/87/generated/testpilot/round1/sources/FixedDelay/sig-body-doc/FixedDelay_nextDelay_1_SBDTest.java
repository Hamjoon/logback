package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Unit test for {@link FixedDelay#nextDelay()}.
 */
public class FixedDelay_nextDelay_1_SBDTest {

    @Test
    public void testNextDelay() throws Exception {
        // Create an instance using the no‑arg constructor (if any)
        FixedDelay fd = new FixedDelay();

        // Prepare the internal state via reflection
        Field nextDelayField = FixedDelay.class.getDeclaredField("nextDelay");
        nextDelayField.setAccessible(true);
        long initialDelay = 123L;
        nextDelayField.setLong(fd, initialDelay);

        Field subsequentDelayField = FixedDelay.class.getDeclaredField("subsequentDelay");
        subsequentDelayField.setAccessible(true);
        long subsequentDelay = 456L;
        subsequentDelayField.setLong(fd, subsequentDelay);

        // Invoke the method under test
        long returnedDelay = fd.nextDelay();

        // Verify that the returned value is the original nextDelay
        assertEquals("nextDelay() should return the current delay value", initialDelay, returnedDelay);

        // Verify that the internal nextDelay has been updated to subsequentDelay
        long updatedNextDelay = nextDelayField.getLong(fd);
        assertEquals("nextDelay() should update the internal nextDelay to subsequentDelay", subsequentDelay, updatedNextDelay);
    }
}
