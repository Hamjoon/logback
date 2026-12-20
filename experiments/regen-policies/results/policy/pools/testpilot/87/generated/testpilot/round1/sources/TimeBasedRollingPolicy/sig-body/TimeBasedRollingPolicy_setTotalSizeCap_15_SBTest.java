package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_SBTest {

    @Test
    public void testSetTotalSizeCap() {
        // Create a raw‑type instance of the policy (the generic type is not relevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Initially the totalSizeCap should be null
        assertNull("totalSizeCap should be null before it is set", policy.getTotalSizeCap());

        // Set a concrete size and verify that the getter returns the same instance
        FileSize size = new FileSize(2L * 1024L * 1024L); // 2 MiB
        policy.setTotalSizeCap(size);
        assertEquals("totalSizeCap should be the value that was set", size, policy.getTotalSizeCap());

        // Setting the cap to null should clear the field
        policy.setTotalSizeCap(null);
        assertNull("totalSizeCap should be null after being cleared", policy.getTotalSizeCap());
    }
}
