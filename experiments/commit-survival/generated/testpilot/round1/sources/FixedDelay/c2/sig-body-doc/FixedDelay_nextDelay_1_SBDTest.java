package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link FixedDelay#nextDelay()} method.
 * The method should return the current {@code nextDelay} value and then
 * replace it with {@code subsequentDelay}.
 */
public class FixedDelay_nextDelay_1_SBDTest {

    @Test
    public void testNextDelay() throws Exception {
        // Create an instance using the default constructor (it exists in the library)
        FixedDelay fd = new FixedDelay();

        // Use reflection to set the private fields to known values
        Field nextDelayField = FixedDelay.class.getDeclaredField("nextDelay");
        Field subsequentDelayField = FixedDelay.class.getDeclaredField("subsequentDelay");
        nextDelayField.setAccessible(true);
        subsequentDelayField.setAccessible(true);

        // Initialise the fields
        long initialDelay = 123L;
        long subsequentDelay = 456L;
        nextDelayField.setLong(fd, initialDelay);
        subsequentDelayField.setLong(fd, subsequentDelay);

        // Call the method under test
        long returned = fd.nextDelay();

        // Verify that the returned value is the original nextDelay
        assertEquals("nextDelay() should return the current delay value", initialDelay, returned);

        // Verify that the internal nextDelay field has been updated to subsequentDelay
        long updatedNextDelay = nextDelayField.getLong(fd);
        assertEquals("After nextDelay() the internal nextDelay should be set to subsequentDelay",
                subsequentDelay, updatedNextDelay);
    }
}
