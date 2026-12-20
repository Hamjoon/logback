package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.LengthCounter;
import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getLengthCounter_10_SBTest {

    @Test
    public void testGetLengthCounter() throws Exception {
        // Create a real TimeBasedRollingPolicy instance (raw type to avoid generic hassles)
        TimeBasedRollingPolicy<?> policy = new TimeBasedRollingPolicy<>();

        // Mock the LengthCounter that we expect to be returned
        LengthCounter expectedCounter = Mockito.mock(LengthCounter.class);

        // Mock the TimeBasedFileNamingAndTriggeringPolicy and stub its getLengthCounter()
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(mockNamingPolicy.getLengthCounter()).thenReturn(expectedCounter);

        // Inject the mock naming policy into the TimeBasedRollingPolicy via reflection
        Field namingPolicyField = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingPolicyField.setAccessible(true);
        namingPolicyField.set(policy, mockNamingPolicy);

        // Invoke the method under test
        LengthCounter actualCounter = policy.getLengthCounter();

        // Verify that the returned LengthCounter is exactly the one supplied by the mock naming policy
        assertSame("TimeBasedRollingPolicy#getLengthCounter should delegate to the naming policy",
                expectedCounter, actualCounter);
    }
}
