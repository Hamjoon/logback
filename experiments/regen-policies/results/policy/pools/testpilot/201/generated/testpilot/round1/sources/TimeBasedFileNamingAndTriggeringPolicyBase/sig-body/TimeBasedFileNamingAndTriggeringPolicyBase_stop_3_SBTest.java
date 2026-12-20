package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 * The method should set the internal {@code started} flag to {@code false}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_SBTest {

    @Test
    public void testStop() {
        // Create a mock of the abstract class that calls real methods for non‑abstract members.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Ensure the policy is started first.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke stop() – the method under test.
        policy.stop();

        // Verify that the started flag has been cleared.
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
