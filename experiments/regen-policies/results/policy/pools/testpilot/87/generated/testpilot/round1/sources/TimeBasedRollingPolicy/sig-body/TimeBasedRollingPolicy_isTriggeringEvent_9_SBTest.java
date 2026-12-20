package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_SBTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Create a real TimeBasedRollingPolicy instance (generic type Object is sufficient for the test)
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Mock the internal TimeBasedFileNamingAndTriggeringPolicy that actually performs the check
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggerPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Inject the mock into the policy via reflection (the field is package‑private)
        Field triggerField = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        triggerField.setAccessible(true);
        triggerField.set(policy, mockTriggerPolicy);

        // Prepare a dummy active file and a dummy event object
        File activeFile = File.createTempFile("logback-test", ".log");
        activeFile.deleteOnExit();
        Object dummyEvent = new Object();

        // ---- First scenario: the underlying policy reports a triggering event ----
        Mockito.when(mockTriggerPolicy.isTriggeringEvent(activeFile, dummyEvent)).thenReturn(true);
        assertTrue("Policy should report triggering when underlying policy returns true",
                policy.isTriggeringEvent(activeFile, dummyEvent));

        // ---- Second scenario: the underlying policy reports no triggering event ----
        Mockito.when(mockTriggerPolicy.isTriggeringEvent(activeFile, dummyEvent)).thenReturn(false);
        assertFalse("Policy should report non‑triggering when underlying policy returns false",
                policy.isTriggeringEvent(activeFile, dummyEvent));

        // Verify that the delegate was called exactly twice (once per scenario)
        Mockito.verify(mockTriggerPolicy, Mockito.times(2))
                .isTriggeringEvent(activeFile, dummyEvent);
    }
}
