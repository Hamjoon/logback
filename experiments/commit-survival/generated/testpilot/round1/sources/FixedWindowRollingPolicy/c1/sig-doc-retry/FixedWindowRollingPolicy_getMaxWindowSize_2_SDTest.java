package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_SDTest {

    /**
     * Exposes the protected {@code getMaxWindowSize()} method via a public wrapper.
     */
    private static class TestPolicy extends FixedWindowRollingPolicy {
        public int exposeGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() {
        TestPolicy policy = new TestPolicy();

        // The default implementation of FixedWindowRollingPolicy defines a max window size of 20.
        int maxWindowSize = policy.exposeGetMaxWindowSize();

        assertEquals("The default max window size should be 20", 20, maxWindowSize);
    }
}
