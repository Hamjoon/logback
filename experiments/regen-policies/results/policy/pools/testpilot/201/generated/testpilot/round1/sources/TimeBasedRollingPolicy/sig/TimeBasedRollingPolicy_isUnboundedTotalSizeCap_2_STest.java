package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_STest {

    /**
     * A thin concrete subclass that exposes the protected {@code isUnboundedTotalSizeCap()}
     * method for testing.
     */
    private static class TestPolicy extends TimeBasedRollingPolicy<Object> {
        boolean isUnboundedTotalSizeCapPublic() {
            return super.isUnboundedTotalSizeCap();
        }
    }

    @Test
    public void testIsUnboundedTotalSizeCap() {
        TestPolicy policy = new TestPolicy();

        // 1. By default the policy should treat the total size cap as unbounded.
        assertTrue("Default totalSizeCap should be considered unbounded", policy.isUnboundedTotalSizeCapPublic());

        // 2. When a bounded size is supplied, the method must return false.
        policy.setTotalSizeCap(new FileSize(10L));
        assertFalse("A bounded totalSizeCap should not be considered unbounded", policy.isUnboundedTotalSizeCapPublic());

        // 3. When the special unbounded constant is used, the method must return true.
        policy.setTotalSizeCap(new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP));
        assertTrue("Explicit unbounded totalSizeCap should be considered unbounded", policy.isUnboundedTotalSizeCapPublic());
    }
}
