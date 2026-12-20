package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_setFileNamePattern_2_SBTest {

    /**
     * Verify that {@link RollingPolicyBase#setFileNamePattern(String)} stores the
     * supplied pattern in the protected {@code fileNamePatternStr} field and that
     * the public accessor (if present) returns the same value.
     */
    @Test
    public void testSetFileNamePattern() {
        // Arrange – create a concrete instance of the abstract base class
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Pre‑condition: the field should be null before any call
        assertNull("fileNamePatternStr must be null before setting a pattern", policy.fileNamePatternStr);

        // Act – set a realistic file name pattern
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        policy.setFileNamePattern(pattern);

        // Assert – the protected field is updated
        assertEquals("fileNamePatternStr should contain the pattern passed to setFileNamePattern",
                pattern, policy.fileNamePatternStr);

        // Also assert via the public getter (present in the real class) if it exists
        // The getter is defined in RollingPolicyBase, so we can safely call it.
        assertEquals("getFileNamePattern() must return the same pattern", pattern, policy.getFileNamePattern());
    }

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} required for instantiation.
     * All abstract methods are given no‑op implementations because the test only
     * exercises {@code setFileNamePattern}.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase<Object> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public void setParent(FileAppender<Object> parent) {
            // no‑op
        }

        @Override
        public FileAppender<Object> getParent() {
            return null;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }
}
