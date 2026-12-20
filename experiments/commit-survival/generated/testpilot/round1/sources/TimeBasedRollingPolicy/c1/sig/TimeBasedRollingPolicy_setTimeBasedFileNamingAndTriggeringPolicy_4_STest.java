package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_4_STest {

    @Test
    public void testSetTimeBasedFileNamingAndTriggeringPolicy() {
        // Arrange: create a real context and a TimeBasedRollingPolicy instance
        Context context = new ContextBase();
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(context);

        // Create a mock TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Act: set the mock naming/triggering policy on the rolling policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);

        // Assert: the mock should have received the same context
        Mockito.verify(mockNamingPolicy, Mockito.times(1)).setContext(context);

        // Assert: the getter should return the same instance that was set
        assertSame("The naming/triggering policy should be stored inside the rolling policy",
                mockNamingPolicy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy());
    }
}
