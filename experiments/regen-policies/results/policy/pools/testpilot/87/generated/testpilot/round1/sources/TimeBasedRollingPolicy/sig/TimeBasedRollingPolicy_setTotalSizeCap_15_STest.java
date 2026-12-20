package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_STest {

    @Test
    public void testSetTotalSizeCap() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // 1. Set a non‑null size and verify it is stored correctly
        FileSize tenMegabytes = FileSize.valueOf("10MB");
        policy.setTotalSizeCap(tenMegabytes);
        assertEquals("The totalSizeCap should be the value that was set", tenMegabytes, policy.getTotalSizeCap());

        // 2. Set the size to null and verify the field is cleared
        policy.setTotalSizeCap(null);
        assertNull("The totalSizeCap should be null after setting a null value", policy.getTotalSizeCap());
    }
}
