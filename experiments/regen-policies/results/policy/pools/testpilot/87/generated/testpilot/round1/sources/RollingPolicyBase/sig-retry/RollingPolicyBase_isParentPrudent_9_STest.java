package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#isParentPrudent()}.
 */
public class RollingPolicyBase_isParentPrudent_9_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and exercise {@code isParentPrudent()}.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public void rollover() {
            // no‑op for test
        }

        // -----------------------------------------------------------------
        // The abstract methods required by RollingPolicyBase.
        // They are not used by the test, so a simple stub implementation
        // returning {@code null} is sufficient.
        // -----------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }
    }

    @Test
    public void testIsParentPrudent() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // 1. No parent set → should be false
        assertFalse("When parent is null, isParentPrudent() must return false",
                policy.isParentPrudent());

        // 2. Parent set but not prudent → should be false
        @SuppressWarnings("unchecked")
        FileAppender<Object> nonPrudentAppender = Mockito.mock(FileAppender.class);
        Mockito.when(nonPrudentAppender.isPrudent()).thenReturn(false);
        policy.setParent(nonPrudentAppender);
        assertFalse("When parent.isPrudent() is false, isParentPrudent() must return false",
                policy.isParentPrudent());

        // 3. Parent set and prudent → should be true
        Mockito.when(nonPrudentAppender.isPrudent()).thenReturn(true);
        assertTrue("When parent.isPrudent() is true, isParentPrudent() must return true",
                policy.isParentPrudent());
    }
}
