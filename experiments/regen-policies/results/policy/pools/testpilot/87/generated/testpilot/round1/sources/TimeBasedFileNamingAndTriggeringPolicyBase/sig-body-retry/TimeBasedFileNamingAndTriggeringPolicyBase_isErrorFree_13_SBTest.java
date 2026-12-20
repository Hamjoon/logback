package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for the protected {@code isErrorFree()} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_13_SBTest {

    /**
     * Minimal concrete subclass that allows instantiation of the abstract base class.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        /**
         * The triggering method required by {@link TriggeringPolicy}.
         *
         * @param activeFile the currently active log file (ignored)
         * @param event      the logging event (ignored)
         * @return always {@code false} for this dummy implementation
         */
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "dummy.log";
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy.log";
        }
    }

    @Test
    public void testIsErrorFree() throws Exception {
        DummyPolicy policy = new DummyPolicy();

        // By default the policy should be error‑free.
        assertTrue("Policy should be error‑free after construction", policy.isErrorFree());

        // Use reflection to flip the protected 'errorFree' flag.
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);
        errorFreeField.set(policy, Boolean.FALSE);

        // Now the method should report that the policy is not error‑free.
        assertFalse("Policy should report not error‑free after flag manipulation",
                policy.isErrorFree());
    }
}
