package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StatusUtil_timeOfLastReset_19_STest {

    @Test
    public void testTimeOfLastReset() {
        // Create an instance of StatusUtil (its methods are non‑static)
        StatusUtil statusUtil = new StatusUtil();

        // Before any reset the timestamp should be the default value (0)
        assertEquals(0L, statusUtil.timeOfLastReset());

        // Create a mock Context and trigger a reset
        Context mockContext = Mockito.mock(Context.class);
        long beforeReset = System.currentTimeMillis();
        statusUtil.reset(mockContext);
        long afterReset = System.currentTimeMillis();

        // The recorded reset time must lie between the two captured instants
        long recordedResetTime = statusUtil.timeOfLastReset();
        assertTrue(
                "Recorded reset time should be between the timestamps taken before and after the reset",
                recordedResetTime >= beforeReset && recordedResetTime <= afterReset
        );
    }
}
