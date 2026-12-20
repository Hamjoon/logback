package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_timeOfLastReset_19_SDTest {

    // The system property key used by StatusUtil.timeOfLastReset()
    private static final String STATUS_LAST_RESET_KEY = "logback.status.lastReset";

    @Test
    public void testTimeOfLastReset() {
        String original = System.getProperty(STATUS_LAST_RESET_KEY);
        StatusUtil statusUtil = new StatusUtil(); // non‑static instance

        try {
            // No property set → should return -1
            System.clearProperty(STATUS_LAST_RESET_KEY);
            assertEquals(-1L, statusUtil.timeOfLastReset());

            // Valid long value → should return the same value
            long now = System.currentTimeMillis();
            System.setProperty(STATUS_LAST_RESET_KEY, Long.toString(now));
            assertEquals(now, statusUtil.timeOfLastReset());

            // Invalid (non‑numeric) value → should return -1
            System.setProperty(STATUS_LAST_RESET_KEY, "notANumber");
            assertEquals(-1L, statusUtil.timeOfLastReset());
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty(STATUS_LAST_RESET_KEY, original);
            } else {
                System.clearProperty(STATUS_LAST_RESET_KEY);
            }
        }
    }
}
