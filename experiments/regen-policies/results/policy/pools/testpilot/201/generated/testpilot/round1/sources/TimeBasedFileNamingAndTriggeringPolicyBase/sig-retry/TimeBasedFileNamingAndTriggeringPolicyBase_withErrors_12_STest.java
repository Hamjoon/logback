package ch.qos.logback.core.rolling;

import java.io.File;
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
     * implements the abstract methods required by the base class.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** Expose the protected method for the test */
        void callWithErrors() {
            super.withErrors();
        }

        /* -----------------------------------------------------------------
         *  Implement the abstract methods from TriggeringPolicy.
         *  They are not exercised by this test, so a simple stub is enough.
         * ----------------------------------------------------------------- */
        @Override
        public boolean isTriggeringEvent(Object event) {
            return false;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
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
