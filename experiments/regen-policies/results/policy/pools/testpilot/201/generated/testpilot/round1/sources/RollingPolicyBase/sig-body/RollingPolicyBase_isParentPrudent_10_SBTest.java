package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#isParentPrudent()}.
 */
public class RollingPolicyBase_isParentPrudent_10_SBTest {

    /**
     * Verifies that {@code isParentPrudent()} simply delegates to the parent appender's
     * {@code isPrudent()} method.
     */
    @Test
    public void testIsParentPrudent() {
        // Create a mock FileAppender
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockParent = Mockito.mock(FileAppender.class);

        // Stub isPrudent() to return true first
        Mockito.when(mockParent.isPrudent()).thenReturn(true);

        // Minimal concrete subclass of RollingPolicyBase for testing
        RollingPolicyBase<Object> policy = new RollingPolicyBase<Object>() {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            public boolean isStarted() { return true; }
        };

        // Inject the mock parent
        policy.setParent(mockParent);

        // Expect true when parent reports prudent
        assertTrue("isParentPrudent() should return true when parent.isPrudent() is true",
                policy.isParentPrudent());

        // Change stub to return false and verify delegation again
        Mockito.when(mockParent.isPrudent()).thenReturn(false);
        assertFalse("isParentPrudent() should return false when parent.isPrudent() is false",
                policy.isParentPrudent());
    }
}
