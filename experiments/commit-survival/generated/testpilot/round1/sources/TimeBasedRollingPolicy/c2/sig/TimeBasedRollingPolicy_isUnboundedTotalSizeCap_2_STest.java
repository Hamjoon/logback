package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_STest {

    /**
     * Helper subclass that exposes the protected {@code isUnboundedTotalSizeCap()}
     * method for testing.
     */
    private static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy<Object> {
        // expose the protected method as public for the test
        public boolean isUnboundedTotalSizeCapPublic() {
            return super.isUnboundedTotalSizeCap();
        }
    }

    @Test
    public void testIsUnboundedTotalSizeCap() {
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();

        // 1. Default state – totalSizeCap is null → unbounded
        assertTrue("When totalSizeCap is not set the policy should be unbounded",
                policy.isUnboundedTotalSizeCapPublic());

        // 2. Set a finite totalSizeCap → bounded
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        assertFalse("A finite totalSizeCap should make the policy bounded",
                policy.isUnboundedTotalSizeCapPublic());

        // 3. Set totalSizeCap to Long.MAX_VALUE (the sentinel for unbounded) → unbounded
        policy.setTotalSizeCap(new FileSize(Long.MAX_VALUE));
        assertTrue("A totalSizeCap equal to Long.MAX_VALUE should be treated as unbounded",
                policy.isUnboundedTotalSizeCapPublic());
    }
}
