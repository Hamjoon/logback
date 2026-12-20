package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getLengthCounter_10_STest {

    @Test
    public void testGetLengthCounter() throws Exception {
        // Create a TimeBasedRollingPolicy instance for a generic type (Object)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Minimal required configuration
        policy.setContext(new ContextBase());
        // A simple file name pattern that satisfies the policy's validation logic
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Start the policy – this triggers internal initialisation, including the LengthCounter
        policy.start();

        // -----------------------------------------------------------------
        // The LengthCounter class is package‑private, therefore we have to
        // obtain it via reflection.
        // -----------------------------------------------------------------
        Method getLengthCounterMethod = TimeBasedRollingPolicy.class
                .getDeclaredMethod("getLengthCounter");
        getLengthCounterMethod.setAccessible(true);
        Object counter = getLengthCounterMethod.invoke(policy);
        assertNotNull("LengthCounter should not be null after start()", counter);

        // Verify the initial length (should be 0)
        Method getLengthMethod = counter.getClass().getMethod("getLength");
        long initialLength = (Long) getLengthMethod.invoke(counter);
        assertEquals("Initial length should be 0", 0L, initialLength);

        // Increment the counter and verify the new value
        Method incrementMethod = counter.getClass()
                .getMethod("increment", long.class);
        incrementMethod.invoke(counter, 123L);

        long afterIncrement = (Long) getLengthMethod.invoke(counter);
        assertEquals("Length after increment should reflect the added value", 123L, afterIncrement);

        // Clean up
        policy.stop();
    }
}
