package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.spi.TimeBasedFileNamingAndTriggeringPolicy;
import java.io.File;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_SBDTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Arrange: create a TimeBasedRollingPolicy instance and inject a mock
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockPolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Use reflection to set the private field
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(policy, mockPolicy);

        // Prepare dummy arguments
        File activeFile = new File("dummy.log");
        Object event = new Object();

        // Define mock behaviour
        Mockito.when(mockPolicy.isTriggeringEvent(activeFile, event)).thenReturn(true);

        // Act: invoke the method under test
        boolean result = policy.isTriggeringEvent(activeFile, event);

        // Assert: result should be whatever the mock returned and the mock should have been called once
        assertTrue("The delegating method should return true as supplied by the mock", result);
        Mockito.verify(mockPolicy, Mockito.times(1)).isTriggeringEvent(activeFile, event);
    }
}
