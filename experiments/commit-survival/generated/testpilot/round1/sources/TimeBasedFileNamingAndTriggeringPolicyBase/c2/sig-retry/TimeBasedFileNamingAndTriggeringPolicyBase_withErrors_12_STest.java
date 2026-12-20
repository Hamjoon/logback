package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code withErrors()} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The test creates a concrete subclass that exposes the error handling
 * behaviour. It verifies that:
 * <ul>
 *   <li>The internal {@code errorCount} field is incremented on each call.</li>
 *   <li>An error message is recorded only on the first invocation.</li>
 * </ul>
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_12_STest {

    /**
     * Minimal concrete implementation of the abstract base class.
     * It overrides {@code addError(String)} to capture error messages
     * in a list that the test can inspect.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        private final List<String> capturedErrors = new ArrayList<>();

        // -----------------------------------------------------------------
        // Abstract method stubs – they are not used by the test.
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy.log";
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return "dummy.log";
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "dummy";
        }

        // -----------------------------------------------------------------
        // Capture error messages instead of delegating to the real Context.
        // -----------------------------------------------------------------
        @Override
        public void addError(String msg) {          // must be public to match ContextAwareBase
            capturedErrors.add(msg);
        }

        // Helper to expose the captured error messages to the test.
        List<String> getCapturedErrors() {
            return capturedErrors;
        }

        // Expose the protected withErrors() for the test.
        void invokeWithErrors() {
            super.withErrors();
        }
    }

    @Test
    public void testWithErrors() throws Exception {
        TestPolicy policy = new TestPolicy();

        // First invocation – should increment errorCount and record an error.
        policy.invokeWithErrors();

        // Second invocation – should increment errorCount but NOT record another error.
        policy.invokeWithErrors();

        // -----------------------------------------------------------------
        // Verify the internal errorCount field.
        // -----------------------------------------------------------------
        Field errorCountField = ContextAwareBase.class.getDeclaredField("errorCount");
        errorCountField.setAccessible(true);
        int errorCount = (int) errorCountField.get(policy);
        assertEquals("errorCount should be incremented twice", 2, errorCount);

        // -----------------------------------------------------------------
        // Verify that only one error message was captured.
        // -----------------------------------------------------------------
        List<String> errors = policy.getCapturedErrors();
        assertEquals("Only the first call should log an error", 1, errors.size());

        // The exact message is implementation‑specific; we only assert that it is non‑empty.
        MatcherAssert.assertThat(
                "Logged error message should not be empty",
                errors.get(0),
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
