package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;

/**
 * Tests the {@code isStarted()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract base class.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy = new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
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
                return "dummy.log";
            }

            @Override
            public String getCurrentPeriodsFileNameWithoutCompressionSuffix(int i) {
                return "dummy.log";
            }

            @Override
            public void setArchiveRemover(ArchiveRemover archiveRemover) {
                // no‑op for this test
            }

            @Override
            public ArchiveRemover getArchiveRemover() {
                return null;
            }

            @Override
            public void setDateTokenConverter(DateTokenConverter dateTokenConverter) {
                // no‑op for this test
            }

            @Override
            public DateTokenConverter getDateTokenConverter() {
                return null;
            }

            @Override
            public void setRollingCalendar(RollingCalendar rollingCalendar) {
                // no‑op for this test
            }

            @Override
            public RollingCalendar getRollingCalendar() {
                return null;
            }

            // The abstract method from TriggeringPolicy that must be implemented.
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // For the purpose of this test we never trigger.
                return false;
            }
        };

        // Initially the policy must not be started.
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // Provide a mock Context – the base class needs a context for start().
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Set a valid file name pattern so that start() can succeed.
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", null);
        policy.setFileNamePattern(fnp);

        // Start the policy.
        policy.start();

        // After start() the policy must report started.
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Stopping the policy should reset the flag.
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
