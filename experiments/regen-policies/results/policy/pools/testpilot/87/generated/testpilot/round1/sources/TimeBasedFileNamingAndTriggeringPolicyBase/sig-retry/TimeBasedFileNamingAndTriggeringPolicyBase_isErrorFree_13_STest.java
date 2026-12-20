package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.File;

/**
 * Tests for the protected {@code isErrorFree()} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_13_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code isErrorFree()}
     * method for testing and provides dummy implementations for the abstract
     * methods required by {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** Expose the protected method for the test. */
        boolean callIsErrorFree() {
            return super.isErrorFree();
        }

        /** Dummy implementation – not relevant for this test. */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        /** Dummy implementation – not relevant for this test. */
        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return "dummyPattern";
        }
    }

    @Test
    public void testIsErrorFree() throws Exception {
        TestPolicy policy = new TestPolicy();

        // By default the policy should be error‑free.
        assertTrue("Policy should be error‑free after construction", policy.callIsErrorFree());

        // Flip the internal flag to false via reflection.
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);
        errorFreeField.set(policy, Boolean.FALSE);
        assertFalse("Policy should report not error‑free after flag is set to false",
                policy.callIsErrorFree());

        // Set the flag back to true and verify again.
        errorFreeField.set(policy, Boolean.TRUE);
        assertTrue("Policy should report error‑free after flag is set back to true",
                policy.callIsErrorFree());
    }
}
