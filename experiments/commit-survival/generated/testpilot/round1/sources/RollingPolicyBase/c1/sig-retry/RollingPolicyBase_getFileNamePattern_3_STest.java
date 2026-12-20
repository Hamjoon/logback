package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getFileNamePattern_3_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and exercise {@code getFileNamePattern()}.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        /**
         * {@link RollingPolicy} requires this method, but it is not needed for the
         * current test, so we simply return {@code null}.
         */
        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testGetFileNamePattern() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Before any configuration the pattern should be null.
        assertNull("Pattern should be null before it is set", policy.getFileNamePattern());

        // Provide a context – required by FileNamePattern internally.
        policy.setContext(new ContextBase());

        // Set a concrete file name pattern.
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(expectedPattern);

        // The getter must return exactly the pattern we supplied.
        assertEquals("Getter should return the pattern that was set", expectedPattern,
                policy.getFileNamePattern());
    }
}
