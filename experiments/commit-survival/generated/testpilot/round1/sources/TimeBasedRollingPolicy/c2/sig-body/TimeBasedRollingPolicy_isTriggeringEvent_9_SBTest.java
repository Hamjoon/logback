package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_SBTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Arrange – create a TimeBasedRollingPolicy instance and inject a mock
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Prepare two distinct (file, event) pairs
        File fileTrue = new File("activeTrue.log");
        Object eventTrue = new Object();

        File fileFalse = new File("activeFalse.log");
        Object eventFalse = new Object();

        // Configure the mock to return true for the first pair and false for the second
        Mockito.when(mockNamingPolicy.isTriggeringEvent(fileTrue, eventTrue)).thenReturn(true);
        Mockito.when(mockNamingPolicy.isTriggeringEvent(fileFalse, eventFalse)).thenReturn(false);

        // Inject the mock into the policy via reflection (the field is private)
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(policy, mockNamingPolicy);

        // Act & Assert – verify delegation works correctly
        assertTrue("Expected triggering event to be true", policy.isTriggeringEvent(fileTrue, eventTrue));
        assertFalse("Expected triggering event to be false", policy.isTriggeringEvent(fileFalse, eventFalse));

        // Verify that the mock was called exactly once for each pair
        Mockito.verify(mockNamingPolicy, Mockito.times(1)).isTriggeringEvent(fileTrue, eventTrue);
        Mockito.verify(mockNamingPolicy, Mockito.times(1)).isTriggeringEvent(fileFalse, eventFalse);
    }
}
