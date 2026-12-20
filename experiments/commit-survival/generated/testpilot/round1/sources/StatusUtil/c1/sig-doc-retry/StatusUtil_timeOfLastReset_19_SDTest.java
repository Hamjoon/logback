package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_timeOfLastReset_19_SDTest {

    @Test
    public void testTimeOfLastReset() {
        // Preserve any existing value so we don't interfere with other tests / the environment
        String original = System.getProperty(StatusUtil.STATUS_LAST_RESET);
        try {
            // 1. Valid numeric value should be returned as a long
            System.setProperty(StatusUtil.STATUS_LAST_RESET, "123456789");
            assertEquals(123456789L, new StatusUtil().timeOfLastReset());

            // 2. Non‑numeric value should cause the method to return -1
            System.setProperty(StatusUtil.STATUS_LAST_RESET, "notANumber");
            assertEquals(-1L, new StatusUtil().timeOfLastReset());

            // 3. Missing property should also result in -1
            System.clearProperty(StatusUtil.STATUS_LAST_RESET);
            assertEquals(-1L, new StatusUtil().timeOfLastReset());
        } finally {
            // Restore the original property value (or clear it if it was not set)
            if (original != null) {
                System.setProperty(StatusUtil.STATUS_LAST_RESET, original);
            } else {
                System.clearProperty(StatusUtil.STATUS_LAST_RESET);
            }
        }
    }
}
