package ch.qos.logback.core.rolling;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.assertTrue;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_SDTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Arrange – create a mock of the internal triggering policy using reflection
        @SuppressWarnings("unchecked")
        ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggerPolicy =
                (ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy<Object>)
                        Mockito.mock((Class<?>) Class.forName(
                                "ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy"));

        Mockito.when(mockTriggerPolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.isNull()))
                .thenReturn(true);

        // Create the policy under test
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Inject the mock into the private field 'timeBasedFileNamingAndTriggeringPolicy'
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(policy, mockTriggerPolicy);

        // Act – call the method under test
        File activeFile = new File("dummy.log");
        boolean result = policy.isTriggeringEvent(activeFile, null);

        // Assert – the result should be the value returned by the mock
        assertTrue("isTriggeringEvent should delegate to the internal policy and return true", result);
        Mockito.verify(mockTriggerPolicy).isTriggeringEvent(activeFile, null);
    }
}
