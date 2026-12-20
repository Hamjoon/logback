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
     * Verifies that {@code isParentPrudent()} correctly delegates to the
     * {@code isPrudent()} method of the parent {@link FileAppender}.
     */
    @Test
    public void testIsParentPrudent() {
        // ----- case 1: parent reports prudent = true -----
        @SuppressWarnings("unchecked")
        FileAppender<Object> prudentParent = Mockito.mock(FileAppender.class);
        Mockito.when(prudentParent.isPrudent()).thenReturn(true);

        DummyRollingPolicy policy = new DummyRollingPolicy();
        policy.setParentForTest(prudentParent);

        assertTrue(
                "Expected isParentPrudent() to return true when parent.isPrudent() is true",
                policy.callIsParentPrudent()
        );

        // ----- case 2: parent reports prudent = false -----
        @SuppressWarnings("unchecked")
        FileAppender<Object> nonPrudentParent = Mockito.mock(FileAppender.class);
        Mockito.when(nonPrudentParent.isPrudent()).thenReturn(false);

        policy.setParentForTest(nonPrudentParent);

        assertFalse(
                "Expected isParentPrudent() to return false when parent.isPrudent() is false",
                policy.callIsParentPrudent()
        );
    }

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} required for testing.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public boolean isTriggeringEvent(Object eventObject) {
            return false;
        }

        /** Expose the protected {@code setParent} method for the test. */
        public void setParentForTest(FileAppender<?> parent) {
            super.setParent(parent);
        }

        /** Expose the protected {@code isParentPrudent} method for the test. */
        public boolean callIsParentPrudent() {
            return super.isParentPrudent();
        }
    }
}
