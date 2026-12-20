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
 * Tests the protected {@code withErrors()} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}. The method should set the
 * internal {@code errorFree} flag to {@code false}. Because the method is
 * protected we use a concrete subclass that inherits the method and we access
 * the {@code errorFree} field via reflection.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_12_SBTest {

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase}. The implementation
     * details are irrelevant for this test – we only need an instance that can
     * invoke the protected {@code withErrors()} method.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // This policy is not used for real triggering in the test.
            return false;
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
    public void testWithErrors() throws Exception {
        DummyPolicy policy = new DummyPolicy();

        // Access the protected 'errorFree' field via reflection.
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);

        // Initially the policy should be error‑free.
        assertTrue("Policy should start error‑free", (Boolean) errorFreeField.get(policy));

        // Invoke the protected method.
        policy.withErrors();

        // After the call the flag must be false.
        assertFalse("Policy should no longer be error‑free after withErrors()",
                (Boolean) errorFreeField.get(policy));

        // Re‑invoking withErrors() must keep the flag false (idempotent).
        policy.withErrors();
        assertFalse("Policy should stay non‑error‑free after a second withErrors() call",
                (Boolean) errorFreeField.get(policy));
    }
}
