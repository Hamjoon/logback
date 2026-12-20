package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

/**
 * Tests for the protected {@code isErrorFree()} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_13_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code isErrorFree()}
     * method as public so it can be exercised from a test.
     *
     * The abstract methods required by {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * are given trivial implementations because they are irrelevant for this
     * particular test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** Expose the protected method for the test. */
        public boolean exposeIsErrorFree() {
            return super.isErrorFree();
        }

        /** Minimal implementation – not used in this test. */
        @Override
        public boolean isTriggeringEvent(File file) {
            // No triggering logic needed for the error‑free test.
            return false;
        }

        /** Minimal implementation – not used in this test. */
        @Override
        public void start() {
            // No start‑up logic needed for the error‑free test.
        }
    }

    @Test
    public void testIsErrorFree() {
        // Arrange: create a fresh instance – it should be error‑free initially.
        TestPolicy policy = new TestPolicy();
        assertTrue("Policy should be error‑free right after construction", policy.exposeIsErrorFree());

        // Act: record an error via the ContextAwareBase API.
        policy.addError("simulated error for testing");

        // Assert: after an error the policy must report not error‑free.
        assertFalse("Policy should report not error‑free after an error", policy.exposeIsErrorFree());
    }
}
