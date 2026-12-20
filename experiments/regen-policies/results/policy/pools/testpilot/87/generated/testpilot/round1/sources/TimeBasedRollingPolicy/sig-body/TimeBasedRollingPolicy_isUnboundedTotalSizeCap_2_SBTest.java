package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_SBTest {

    @Test
    public void testIsUnboundedTotalSizeCap() {
        // Create a policy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // 1. When totalSizeCap is set to the unbounded value (Long.MAX_VALUE),
        //    isUnboundedTotalSizeCap() should return true.
        policy.setTotalSizeCap(new FileSize(Long.MAX_VALUE));
        assertTrue("Policy should report unbounded total size cap when set to Long.MAX_VALUE",
                policy.isUnboundedTotalSizeCap());

        // 2. When totalSizeCap is set to a finite size, the method should return false.
        policy.setTotalSizeCap(new FileSize(1024L)); // 1 KiB
        assertFalse("Policy should report bounded total size cap for a finite size",
                policy.isUnboundedTotalSizeCap());
    }
}
