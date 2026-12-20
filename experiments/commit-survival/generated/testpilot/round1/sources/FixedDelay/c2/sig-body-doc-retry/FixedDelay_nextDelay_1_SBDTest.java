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
        long initialDelay = 123L;
        long subsequentDelay = 456L;

        // Use the constructor that initializes both delays
        FixedDelay fd = new FixedDelay(initialDelay, subsequentDelay);

        // Access the private {@code nextDelay} field via reflection
        Field nextDelayField = FixedDelay.class.getDeclaredField("nextDelay");
        nextDelayField.setAccessible(true);

        // Call the method under test
        long returned = fd.nextDelay();

        // Verify that the returned value is the original {@code nextDelay}
        assertEquals("nextDelay() should return the current delay value", initialDelay, returned);

        // Verify that the internal {@code nextDelay} field has been updated to {@code subsequentDelay}
        long updatedNextDelay = nextDelayField.getLong(fd);
        assertEquals(
                "After nextDelay() the internal nextDelay should be set to subsequentDelay",
                subsequentDelay,
                updatedNextDelay
        );
    }
}
