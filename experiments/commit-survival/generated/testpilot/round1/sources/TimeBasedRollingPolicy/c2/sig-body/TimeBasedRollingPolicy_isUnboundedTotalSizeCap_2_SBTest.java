package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_SBTest {

    @Test
    public void testIsUnboundedTotalSizeCap() {
        // Create a policy instance (type parameter is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // 1. When totalSizeCap is set to the special UNBOUNDED value the method must return true
        policy.setTotalSizeCap(new FileSize(TimeBasedRollingPolicy.UNBOUNDED_TOTAL_SIZE_CAP));
        assertTrue("Expected isUnboundedTotalSizeCap() to be true when totalSizeCap equals UNBOUNDED_TOTAL_SIZE_CAP",
                policy.isUnboundedTotalSizeCap());

        // 2. When totalSizeCap is any finite value the method must return false
        policy.setTotalSizeCap(new FileSize(10L * 1024L * 1024L)); // 10 MB
        assertFalse("Expected isUnboundedTotalSizeCap() to be false when totalSizeCap is finite",
                policy.isUnboundedTotalSizeCap());
    }
}
