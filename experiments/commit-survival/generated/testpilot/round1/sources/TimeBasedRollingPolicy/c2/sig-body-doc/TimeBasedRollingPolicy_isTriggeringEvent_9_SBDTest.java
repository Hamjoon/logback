package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_SBDTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Create a real TimeBasedRollingPolicy instance (type parameter can be Object)
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();

        // Mock the internal TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Stub the mock to return true when its isTriggeringEvent method is called
        when(mockNamingPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);

        // Inject the mock into the rolling policy via reflection (the field is package‑private)
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(rollingPolicy, mockNamingPolicy);

        // Prepare dummy arguments
        File dummyFile = new File("dummy.log");
        Object dummyEvent = new Object();

        // Call the method under test
        boolean result = rollingPolicy.isTriggeringEvent(dummyFile, dummyEvent);

        // Verify that the result matches the stubbed value
        assertTrue("The delegating method should return the value from the mock policy", result);

        // Verify that the mock was invoked exactly once with the same arguments
        verify(mockNamingPolicy, times(1)).isTriggeringEvent(dummyFile, dummyEvent);
    }
}
