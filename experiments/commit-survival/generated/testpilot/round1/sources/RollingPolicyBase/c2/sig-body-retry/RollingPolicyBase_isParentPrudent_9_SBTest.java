package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#isParentPrudent()}.
 */
public class RollingPolicyBase_isParentPrudent_9_SBTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and set a mocked parent {@link FileAppender}.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // No‑op for testing
        }

        @Override
        public String getActiveFileName() {
            // Not needed for this test – return a dummy value.
            return null;
        }
    }

    @Test
    public void testIsParentPrudent() {
        // ----- case 1: parent is prudent -----
        @SuppressWarnings("unchecked")
        FileAppender<Object> prudentAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        Mockito.when(prudentAppender.isPrudent()).thenReturn(true);

        DummyRollingPolicy policyPrudent = new DummyRollingPolicy();
        policyPrudent.setParent(prudentAppender);

        assertTrue("Expected isParentPrudent() to return true when parent.isPrudent() is true",
                policyPrudent.isParentPrudent());

        // ----- case 2: parent is not prudent -----
        @SuppressWarnings("unchecked")
        FileAppender<Object> nonPrudentAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        Mockito.when(nonPrudentAppender.isPrudent()).thenReturn(false);

        DummyRollingPolicy policyNonPrudent = new DummyRollingPolicy();
        policyNonPrudent.setParent(nonPrudentAppender);

        assertFalse("Expected isParentPrudent() to return false when parent.isPrudent() is false",
                policyNonPrudent.isParentPrudent());
    }
}
