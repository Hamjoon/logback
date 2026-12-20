package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_16_STest {

    @Test
    public void testSetTotalSizeCap() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Define a concrete FileSize (10 MB) and set it
        FileSize tenMegabytes = new FileSize(10 * 1024 * 1024);
        policy.setTotalSizeCap(tenMegabytes);

        // Verify that the getter returns the same instance that was set
        assertEquals("TotalSizeCap should be the value that was set", tenMegabytes, policy.getTotalSizeCap());

        // Setting a different size should replace the previous value
        FileSize oneMegabyte = new FileSize(1 * 1024 * 1024);
        policy.setTotalSizeCap(oneMegabyte);
        assertEquals("TotalSizeCap should be updated to the new value", oneMegabyte, policy.getTotalSizeCap());

        // Setting null should clear the value (the policy allows null, which means “no cap”)
        policy.setTotalSizeCap(null);
        assertNull("TotalSizeCap should be null after setting null", policy.getTotalSizeCap());
    }
}
