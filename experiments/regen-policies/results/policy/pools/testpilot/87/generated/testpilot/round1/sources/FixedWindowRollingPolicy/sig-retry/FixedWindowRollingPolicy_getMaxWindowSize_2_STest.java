package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxWindowSize_2_STest {

    /**
     * Subclass that makes the protected {@code getMaxWindowSize()} method public
     * so it can be exercised from the test.
     */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        public int exposeGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() {
        // -----------------------------------------------------------------
        // Scenario 1: file name pattern contains an explicit max value (%i{10})
        // and the configured maxIndex is smaller. The returned size must be 10.
        // -----------------------------------------------------------------
        TestableFixedWindowRollingPolicy policyWithExplicitMax = new TestableFixedWindowRollingPolicy();
        policyWithExplicitMax.setContext(new ContextBase());
        policyWithExplicitMax.setFileNamePattern("log.%i{10}.txt"); // %i token with max = 10
        policyWithExplicitMax.setMaxIndex(5);                       // smaller than token max
        policyWithExplicitMax.start();
        assertTrue("Policy should be started", policyWithExplicitMax.isStarted());

        int sizeWithExplicitMax = policyWithExplicitMax.exposeGetMaxWindowSize();
        assertEquals("When pattern defines a larger max than maxIndex, the max window size should be the pattern's max",
                10, sizeWithExplicitMax);

        // -----------------------------------------------------------------
        // Scenario 2: file name pattern does NOT define a max value (%i)
        // and the configured maxIndex is the only source of the window size.
        // The returned size must be equal to maxIndex.
        // -----------------------------------------------------------------
        TestableFixedWindowRollingPolicy policyWithoutExplicitMax = new TestableFixedWindowRollingPolicy();
        policyWithoutExplicitMax.setContext(new ContextBase());
        policyWithoutExplicitMax.setFileNamePattern("log.%i.txt"); // %i token without max
        policyWithoutExplicitMax.setMaxIndex(7);                    // this should become the window size
        policyWithoutExplicitMax.start();
        assertTrue("Policy should be started", policyWithoutExplicitMax.isStarted());

        int sizeWithoutExplicitMax = policyWithoutExplicitMax.exposeGetMaxWindowSize();
        assertEquals("When pattern does not define a max, the max window size should be the configured maxIndex",
                7, sizeWithoutExplicitMax);
    }
}
