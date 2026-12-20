package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Unit test for {@link FixedDelay#nextDelay()}.
 *
 * The original test failed because {@link FixedDelay} does not provide a no‑arg
 * constructor.  This fixed version uses the public two‑argument constructor
 * {@code FixedDelay(long initialDelay, long subsequentDelay)} to create the
 * instance with the desired state, then verifies that {@code nextDelay()} returns
 * the current delay and updates the internal {@code nextDelay} field to the
 * subsequent value.
 */
public class FixedDelay_nextDelay_1_SBDTest {

    @Test
    public void testNextDelay() throws Exception {
        // Desired initial and subsequent delays
        long initialDelay = 123L;
        long subsequentDelay = 456L;

        // Create an instance using the public two‑arg constructor
        FixedDelay fd = new FixedDelay(initialDelay, subsequentDelay);

        // Invoke the method under test
        long returnedDelay = fd.nextDelay();

        // Verify that the returned value is the original nextDelay
        assertEquals("nextDelay() should return the current delay value",
                initialDelay, returnedDelay);

        // Verify that the internal nextDelay has been updated to subsequentDelay
        Field nextDelayField = FixedDelay.class.getDeclaredField("nextDelay");
        nextDelayField.setAccessible(true);
        long updatedNextDelay = nextDelayField.getLong(fd);
        assertEquals("nextDelay() should update the internal nextDelay to subsequentDelay",
                subsequentDelay, updatedNextDelay);
    }
}
