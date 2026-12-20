package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_4_SBTest {

    @Test
    public void testSetTimeBasedFileNamingAndTriggeringPolicy() throws Exception {
        // Create a TimeBasedRollingPolicy instance (type parameter is irrelevant for this test)
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();

        // Mock a TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockTrigger =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // 1. Set the mock policy and verify the private field is updated
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTrigger);

        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        Object fieldValue = field.get(rollingPolicy);
        assertSame("The internal timeBasedFileNamingAndTriggeringPolicy should be the mock instance",
                mockTrigger, fieldValue);

        // 2. Set the policy to null and verify the field becomes null
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        Object nullFieldValue = field.get(rollingPolicy);
        assertNull("The internal timeBasedFileNamingAndTriggeringPolicy should be null after setting null",
                nullFieldValue);
    }
}
