package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.assertTrue;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_SBTest {

    @Test
    public void testIsTriggeringEvent() {
        // Create a TimeBasedRollingPolicy instance for a concrete event type (String)
        TimeBasedRollingPolicy<String> rollingPolicy = new TimeBasedRollingPolicy<>();

        // Mock the internal TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<String> mockTriggerPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Prepare dummy inputs
        File dummyFile = new File("dummy.log");
        String dummyEvent = "dummyEvent";

        // Stub the mock to return true when its isTriggeringEvent method is called
        Mockito.when(mockTriggerPolicy.isTriggeringEvent(dummyFile, dummyEvent)).thenReturn(true);

        // Inject the mock into the rolling policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggerPolicy);

        // Invoke the method under test
        boolean result = rollingPolicy.isTriggeringEvent(dummyFile, dummyEvent);

        // Verify that the result matches the stubbed value and that delegation occurred
        assertTrue("The delegating call should return true as stubbed", result);
        Mockito.verify(mockTriggerPolicy).isTriggeringEvent(dummyFile, dummyEvent);
    }
}
