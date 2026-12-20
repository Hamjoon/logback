package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#timeOfLastReset()}.
 */
public class StatusUtil_timeOfLastReset_19_STest {

    @Test
    public void testTimeOfLastReset() {
        // Mock a Context – the concrete behaviour is not needed for this test
        Context mockContext = Mockito.mock(Context.class);

        // Create a StatusUtil instance that works with the mocked Context
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Before any reset the timestamp should be the default (0)
        long initial = statusUtil.timeOfLastReset();
        assertEquals("Initial timeOfLastReset should be 0", 0L, initial);

        // Perform a reset using the StatusUtil instance
        statusUtil.reset();

        // Capture the timestamp immediately after reset
        long afterReset = statusUtil.timeOfLastReset();
        long now = System.currentTimeMillis();

        // The timestamp must be recent: not in the future and not older than 1 second
        assertTrue("timeOfLastReset should be <= current time", afterReset <= now);
        assertTrue("timeOfLastReset should be recent (within 1 second)", afterReset >= now - 1000);
    }
}
