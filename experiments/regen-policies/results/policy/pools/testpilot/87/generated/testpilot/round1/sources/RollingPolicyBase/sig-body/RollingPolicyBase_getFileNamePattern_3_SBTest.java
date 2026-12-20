package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getFileNamePattern_3_SBTest {

    /**
     * Simple concrete implementation of {@link RollingPolicyBase} that
     * provides no‑op implementations for the abstract methods. This allows
     * us to instantiate the class and test the {@code getFileNamePattern()}
     * accessor.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op
        }

        @Override
        public void start() {
            // delegate to the super implementation so the context is set up
            super.start();
        }

        @Override
        public void stop() {
            // delegate to the super implementation
            super.stop();
        }

        @Override
        public String getActiveFileName() {
            // not needed for this test
            return null;
        }
    }

    @Test
    public void testGetFileNamePattern() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // By default the pattern should be null
        assertNull("File name pattern should be null before it is set", policy.getFileNamePattern());

        // Set a concrete pattern and verify the getter returns the same value
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(expectedPattern);
        assertEquals("File name pattern should match the value set via setFileNamePattern",
                expectedPattern, policy.getFileNamePattern());
    }
}
