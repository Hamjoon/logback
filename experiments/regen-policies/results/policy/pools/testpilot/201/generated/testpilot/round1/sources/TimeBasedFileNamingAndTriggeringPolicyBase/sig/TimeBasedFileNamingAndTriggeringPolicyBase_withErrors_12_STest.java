package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code withErrors()} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The method is expected to mark the policy as not error‑free.  The
 * {@code isErrorFree()} accessor (provided by the base class) is used to
 * verify the state before and after invoking {@code withErrors()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_12_STest {

    /**
     * Minimal concrete subclass that exposes {@code withErrors()} and
     * inherits the {@code isErrorFree()} method from the base class.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // expose the protected method for the test
        void callWithErrors() {
            super.withErrors();
        }

        // -----------------------------------------------------------------
        // Stub implementations of the abstract members – they are never
        // exercised by this test.
        // -----------------------------------------------------------------
        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
        }

        @Override
        public DateTokenConverter getDateTokenConverter() {
            return null;
        }

        @Override
        public RollingCalendar getRollingCalendar() {
            return null;
        }

        @Override
        public boolean isTriggeringEvent(Object event) {
            return false;
        }
    }

    @Test
    public void testWithErrors() {
        TestPolicy policy = new TestPolicy();

        // Initially the policy should be error‑free.
        assertTrue("Policy should start in an error‑free state", policy.isErrorFree());

        // Invoke the protected method via the public wrapper.
        policy.callWithErrors();

        // After the call the policy must report that it is no longer error‑free.
        assertFalse("Policy should report errors after withErrors() is called", policy.isErrorFree());
    }
}
