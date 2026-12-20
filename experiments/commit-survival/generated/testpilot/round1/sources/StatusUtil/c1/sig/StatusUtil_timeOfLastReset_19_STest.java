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
        // Before any reset the timestamp should be the default (0)
        long initial = StatusUtil.timeOfLastReset();
        assertEquals("Initial timeOfLastReset should be 0", 0L, initial);

        // Perform a reset using a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        StatusUtil.reset(mockContext);

        // Capture the timestamp immediately after reset
        long afterReset = StatusUtil.timeOfLastReset();
        long now = System.currentTimeMillis();

        // The timestamp must be recent: not in the future and not older than 1 second
        assertTrue("timeOfLastReset should be <= current time", afterReset <= now);
        assertTrue("timeOfLastReset should be recent (within 1 second)", afterReset >= now - 1000);
    }
}
