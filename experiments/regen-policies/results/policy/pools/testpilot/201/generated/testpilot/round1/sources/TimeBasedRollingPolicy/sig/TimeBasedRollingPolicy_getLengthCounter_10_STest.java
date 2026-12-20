package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getLengthCounter_10_STest {

    @Test
    public void testGetLengthCounter() {
        // Create a TimeBasedRollingPolicy instance for a generic type (Object)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Minimal required configuration
        policy.setContext(new ContextBase());
        // A simple file name pattern that satisfies the policy's validation logic
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Start the policy – this triggers internal initialisation, including the LengthCounter
        policy.start();

        // Verify that the LengthCounter is created and initially reports a length of 0
        TimeBasedRollingPolicy.LengthCounter counter = policy.getLengthCounter();
        assertNotNull("LengthCounter should not be null after start()", counter);
        assertEquals("Initial length should be 0", 0L, counter.getLength());

        // Increment the counter and verify the new value
        counter.increment(123L);
        assertEquals("Length after increment should reflect the added value", 123L, counter.getLength());

        // Clean up
        policy.stop();
    }
}
