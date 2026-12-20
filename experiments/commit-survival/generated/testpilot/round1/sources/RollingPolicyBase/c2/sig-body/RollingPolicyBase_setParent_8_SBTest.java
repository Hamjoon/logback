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
     * Verifies that {@code setParent} correctly stores the supplied appender
     * and that a subsequent {@code getParent} returns the same instance.
     * Also checks that passing {@code null} clears the reference.
     */
    @Test
    public void testSetParent() {
        // Create a mock FileAppender
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);

        // Minimal concrete implementation of the abstract RollingPolicyBase
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            public boolean isStarted() { return true; }
        };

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
