package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_STest {

    /**
     * A thin wrapper that makes the protected {@code isUnboundedTotalSizeCap()}
     * method visible for testing.
     */
    private static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy<Object> {
        boolean isUnbounded() {
            return super.isUnboundedTotalSizeCap();
        }
    }

    @Test
    public void testIsUnboundedTotalSizeCap() {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();

        // By default the totalSizeCap is null → the policy should consider the cap unbounded.
        assertTrue("When totalSizeCap is not set the size cap should be unbounded", policy.isUnbounded());

        // Set a finite total size cap and verify the method reports a bounded cap.
        policy.setTotalSizeCap(FileSize.valueOf("100 MB"));
        assertFalse("When a finite totalSizeCap is set the size cap should be bounded", policy.isUnbounded());

        // Explicitly set the cap to null again and verify the unbounded behaviour returns.
        policy.setTotalSizeCap(null);
        assertTrue("When totalSizeCap is reset to null the size cap should be unbounded again", policy.isUnbounded());
    }
}
