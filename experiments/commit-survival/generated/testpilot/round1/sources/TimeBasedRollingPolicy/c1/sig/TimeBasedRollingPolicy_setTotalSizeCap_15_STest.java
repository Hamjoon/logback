package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_STest {

    @Test
    public void testSetTotalSizeCap() {
        // Create a TimeBasedRollingPolicy instance (raw type is acceptable for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Define a size cap and set it on the policy
        FileSize expectedCap = FileSize.valueOf("10MB");
        policy.setTotalSizeCap(expectedCap);

        // Verify that the getter returns the same FileSize instance that was set
        assertEquals("The totalSizeCap should be stored and returned unchanged",
                     expectedCap, policy.getTotalSizeCap());
    }
}
