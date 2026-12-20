package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the delegation performed by {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)}.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_SDTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Create the policy under test
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Mock the internal TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockTrigger =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(mockTrigger.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
               .thenReturn(true);

        // Inject the mock into the policy via reflection
        java.lang.reflect.Field field = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(policy, mockTrigger);

        // Invoke the method under test
        boolean result = policy.isTriggeringEvent(new File("active.log"), new Object());

        // Verify that the result matches the mock's behaviour
        assertTrue("The isTriggeringEvent method should delegate to the mocked policy and return true",
                result);
    }
}
