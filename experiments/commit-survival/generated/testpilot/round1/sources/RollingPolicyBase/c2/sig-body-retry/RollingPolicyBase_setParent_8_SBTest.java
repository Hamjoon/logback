package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#setParent(FileAppender)}.
 */
public class RollingPolicyBase_setParent_8_SBTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} that
     * supplies the abstract members required for the test and exposes the
     * stored parent via a public {@code getParent()} method.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // keep a reference to the parent so we can expose it
        private FileAppender<?> storedParent;

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        /**
         * {@link RollingPolicyBase} already provides a {@code setParent}
         * implementation, but we override it only to remember the value
         * for our public {@code getParent()} accessor.
         */
        @Override
        public void setParent(FileAppender<?> parent) {
            super.setParent(parent);
            this.storedParent = parent;
        }

        /**
         * Exposes the parent that was set via {@code setParent}.
         */
        @Override
        public FileAppender<?> getParent() {
            return storedParent;
        }

        /**
         * Required abstract method from {@link RollingPolicy}.
         */
        @Override
        public String getActiveFileName() {
            // not needed for this test
            return null;
        }
    }

    /**
     * Verifies that {@code setParent} correctly stores the supplied appender
     * and that a subsequent {@code getParent} returns the same instance.
     * Also checks that passing {@code null} clears the reference.
     */
    @Test
    public void testSetParent() {
        // Create a mock FileAppender
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);

        // Use the concrete test implementation
        RollingPolicyBase policy = new TestRollingPolicy();

        // Initially the parent should be null
        assertNull("Parent should be null before setParent()", policy.getParent());

        // Set the mock appender as parent
        policy.setParent(mockAppender);
        // Verify that getParent returns the exact same instance
        assertSame("Parent should be the mock appender after setParent()", mockAppender, policy.getParent());

        // Setting parent to null should clear the reference
        policy.setParent(null);
        assertNull("Parent should be null after setting null", policy.getParent());
    }
}
