package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_timeOfLastReset_19_SDTest {

    @Test
    public void testTimeOfLastReset() {
        String key = CoreConstants.STATUS_LAST_RESET;
        String original = System.getProperty(key);
        try {
            // No property set → should return -1
            System.clearProperty(key);
            assertEquals(-1L, StatusUtil.timeOfLastReset());

            // Valid long value → should return the same value
            long now = System.currentTimeMillis();
            System.setProperty(key, Long.toString(now));
            assertEquals(now, StatusUtil.timeOfLastReset());

            // Invalid (non‑numeric) value → should return -1
            System.setProperty(key, "notANumber");
            assertEquals(-1L, StatusUtil.timeOfLastReset());
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
