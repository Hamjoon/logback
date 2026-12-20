package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_SBTest {

    @Test
    public void testIsUnboundedTotalSizeCap() {
        // Create a policy instance (generic type parameter can be Object)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Case 1: totalSizeCap set to the unbounded value (Long.MAX_VALUE) → should be true
        policy.setTotalSizeCap(new FileSize(Long.MAX_VALUE));
        assertTrue("When totalSizeCap equals the unbounded value the method should return true",
                policy.isUnboundedTotalSizeCap());

        // Case 2: totalSizeCap set to a finite size → should be false
        policy.setTotalSizeCap(new FileSize(10_240L)); // 10 KB
        assertFalse("When totalSizeCap is a finite value the method should return false",
                policy.isUnboundedTotalSizeCap());
    }
}
