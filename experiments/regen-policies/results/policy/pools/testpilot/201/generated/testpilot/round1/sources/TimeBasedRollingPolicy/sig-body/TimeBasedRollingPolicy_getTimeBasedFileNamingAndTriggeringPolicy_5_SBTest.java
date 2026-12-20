package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_SBTest {

    @Test
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() throws Exception {
        // Create a TimeBasedRollingPolicy instance (type parameter is irrelevant for the test)
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();

        // Mock the TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Inject the mock into the private field 'timeBasedFileNamingAndTriggeringPolicy' via reflection
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(rollingPolicy, mockNamingPolicy);

        // Invoke the getter
        TimeBasedFileNamingAndTriggeringPolicy<Object> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();

        // Verify that the getter returns the same instance that was injected
        assertSame("The getter should return the injected TimeBasedFileNamingAndTriggeringPolicy instance",
                mockNamingPolicy, result);
    }
}
