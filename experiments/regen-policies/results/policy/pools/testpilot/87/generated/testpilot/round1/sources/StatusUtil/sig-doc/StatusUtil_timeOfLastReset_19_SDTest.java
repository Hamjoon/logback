package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_timeOfLastReset_19_SDTest {

    @Test
    public void testTimeOfLastReset() {
        String propName = CoreConstants.RESET_TIME_PROPERTY;
        // Preserve any existing value to avoid side‑effects on other tests / the JVM.
        String original = System.getProperty(propName);
        try {
            // 1. No property set → should return -1
            System.clearProperty(propName);
            assertEquals(-1L, StatusUtil.timeOfLastReset());

            // 2. Valid long value set → should be returned unchanged
            long now = System.currentTimeMillis();
            System.setProperty(propName, Long.toString(now));
            assertEquals(now, StatusUtil.timeOfLastReset());

            // 3. Invalid (non‑numeric) value set → should fall back to -1
            System.setProperty(propName, "notANumber");
            assertEquals(-1L, StatusUtil.timeOfLastReset());
        } finally {
            // Restore original property value (or clear it) to keep the environment clean.
            if (original != null) {
                System.setProperty(propName, original);
            } else {
                System.clearProperty(propName);
            }
        }
    }
}
