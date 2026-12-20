package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxWindowSize_2_SBDTest {

    /**
     * Simple subclass that exposes the protected {@code getMaxWindowSize()} method
     * as a public method so it can be invoked from the test.
     */
    private static class ExposedFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        public int getMaxWindowSizePublic() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() {
        ExposedFixedWindowRollingPolicy policy = new ExposedFixedWindowRollingPolicy();
        int maxWindowSize = policy.getMaxWindowSizePublic();

        // The default maximum window size defined in FixedWindowRollingPolicy is 1000.
        // This assertion verifies that the protected method returns that constant.
        assertEquals("FixedWindowRollingPolicy should return the default max window size of 1000",
                1000, maxWindowSize);
    }
}
