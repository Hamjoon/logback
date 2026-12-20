package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_12_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class so that we can
     * instantiate it and invoke the protected {@code withErrors()} method.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return "dummy";
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return "dummy";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }
    }

    @Test
    public void testWithErrors() throws Exception {
        DummyPolicy policy = new DummyPolicy();

        // The field 'errorFree' is declared in the base class and is initially true.
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);
        assertTrue("errorFree should be true before withErrors()", (Boolean) errorFreeField.get(policy));

        // Access the protected method 'withErrors' via reflection.
        Method withErrorsMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("withErrors");
        withErrorsMethod.setAccessible(true);
        withErrorsMethod.invoke(policy);

        // After invoking withErrors, errorFree must be false.
        assertFalse("errorFree should be false after withErrors()", (Boolean) errorFreeField.get(policy));

        // Invoking again must keep the flag false (idempotent behaviour).
        withErrorsMethod.invoke(policy);
        assertFalse("errorFree should remain false after a second withErrors()", (Boolean) errorFreeField.get(policy));
    }
}
