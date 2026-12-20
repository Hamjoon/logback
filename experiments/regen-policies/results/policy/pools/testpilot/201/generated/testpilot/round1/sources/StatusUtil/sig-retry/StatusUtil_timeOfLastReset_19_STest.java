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
        // Mock a Context – the concrete implementation is not needed for this test.
        Context mockContext = Mockito.mock(Context.class);

        // Create a StatusUtil instance that works with the mocked Context.
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Capture the timestamp before any reset – it may be 0 if no reset has happened yet.
        long beforeReset = statusUtil.timeOfLastReset();

        // Perform a reset. The reset method is an instance method (no arguments).
        statusUtil.reset();

        // Capture the timestamp after the reset.
        long afterReset = statusUtil.timeOfLastReset();

        // The timestamp after reset must be greater than the one captured before
        // (or at least non‑zero if there was no previous reset).
        assertTrue("Timestamp after reset should be greater than the one before reset",
                afterReset > beforeReset || beforeReset == 0);

        // The timestamp should be a plausible system time (i.e., not in the future).
        long now = System.currentTimeMillis();
        assertTrue("Timestamp after reset should not be in the future", afterReset <= now);
        assertTrue("Timestamp after reset should be a positive value", afterReset > 0);
    }
}
