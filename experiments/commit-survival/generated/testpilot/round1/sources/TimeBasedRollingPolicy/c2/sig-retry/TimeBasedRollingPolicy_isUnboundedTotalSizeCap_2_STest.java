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

        // 3. Even if totalSizeCap is set to Long.MAX_VALUE it is still considered bounded
        //    (Logback treats any non‑null totalSizeCap as a bound, regardless of its value).
        policy.setTotalSizeCap(new FileSize(Long.MAX_VALUE));
        assertFalse("A totalSizeCap equal to Long.MAX_VALUE is still considered bounded",
                policy.isUnboundedTotalSizeCapPublic());
    }
}
