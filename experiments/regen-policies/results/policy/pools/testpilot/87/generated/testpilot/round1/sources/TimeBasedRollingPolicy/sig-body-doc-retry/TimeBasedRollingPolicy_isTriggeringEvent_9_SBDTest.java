package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_SBDTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Create a real TimeBasedRollingPolicy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());

        // Mock the internal TimeBasedFileNamingAndTriggeringPolicyBase
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> mockTrigger =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class);

        // Inject the mock into the policy via reflection
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(policy, mockTrigger);

        // Prepare a temporary active log file
        File activeFile = File.createTempFile("logback-test", ".log");
        activeFile.deleteOnExit();

        // 1) When the internal policy reports true, the rolling policy must return true
        Mockito.when(mockTrigger.isTriggeringEvent(activeFile, Mockito.any()))
               .thenReturn(true);
        assertTrue("Expected isTriggeringEvent to return true when the delegate does",
                policy.isTriggeringEvent(activeFile, new Object()));

        // 2) When the internal policy reports false, the rolling policy must return false
        Mockito.when(mockTrigger.isTriggeringEvent(activeFile, Mockito.any()))
               .thenReturn(false);
        assertFalse("Expected isTriggeringEvent to return false when the delegate does",
                policy.isTriggeringEvent(activeFile, new Object()));
    }
}
