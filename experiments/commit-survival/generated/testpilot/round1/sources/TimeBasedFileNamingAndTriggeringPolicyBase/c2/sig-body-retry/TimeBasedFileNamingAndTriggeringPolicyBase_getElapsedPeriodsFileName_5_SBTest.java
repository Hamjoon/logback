package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.util.FileSize;
import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that verifies the getter/setter behaviour of the
 * {@code elapsedPeriodsFileName} field in {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_SBTest {

    /**
     * Minimal concrete subclass of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that only implements the single abstract method required for compilation
     * and exposes a setter for the protected {@code elapsedPeriodsFileName} field.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** Allows the test to set the protected field. */
        void setElapsedPeriodsFileName(String name) {
            this.elapsedPeriodsFileName = name;
        }

        /** The only abstract method that must be supplied for the class to be concrete. */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // The policy is not used for triggering in this test, so simply return false.
            return false;
        }
    }

    @Test
    public void testGetElapsedPeriodsFileName() {
        TestPolicy policy = new TestPolicy();

        // By default the field should be null
        assertNull("elapsedPeriodsFileName should be null before being set",
                policy.getElapsedPeriodsFileName());

        // Set a known value and verify the getter returns it unchanged
        String expected = "app-log-2023-01-01.0";
        policy.setElapsedPeriodsFileName(expected);
        assertEquals("Getter should return the value that was set",
                expected, policy.getElapsedPeriodsFileName());
    }
}
