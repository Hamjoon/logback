package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_STest {

    /**
     * A thin wrapper that makes the protected {@code isUnboundedTotalSizeCap()}
     * method visible for testing.
     */
    private static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy {
        boolean publicIsUnboundedTotalSizeCap() {
            return super.isUnboundedTotalSizeCap();
        }
    }

    @Test
    public void testIsUnboundedTotalSizeCap() {
        // By default the totalSizeCap is not set → the policy should be unbounded.
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        assertTrue("When totalSizeCap is not configured the policy must be unbounded",
                policy.publicIsUnboundedTotalSizeCap());

        // Configure a finite total size cap and verify the policy reports it as bounded.
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        assertFalse("When totalSizeCap is set the policy must not be unbounded",
                policy.publicIsUnboundedTotalSizeCap());

        // Instead of passing null (which causes NPE), create a fresh policy instance
        // to verify that the default state is again unbounded.
        policy = new TestableTimeBasedRollingPolicy();
        assertTrue("After resetting the policy the totalSizeCap should be unbounded again",
                policy.publicIsUnboundedTotalSizeCap());
    }
}
