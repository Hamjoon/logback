package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefaultInvocationGate_getInvocationCounter_3_SBTest {

    @Test
    public void testGetInvocationCounter() throws Exception {
        // Create an instance of the class under test
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Verify the default counter value (expected to be 0)
        assertEquals(0L, gate.getInvocationCounter());

        // Use reflection to set the private 'invocationCounter' field to a known value
        Field counterField = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
        counterField.setAccessible(true);
        long expectedValue = 123L;
        counterField.setLong(gate, expectedValue);

        // Verify that getInvocationCounter() returns the value we set via reflection
        assertEquals(expectedValue, gate.getInvocationCounter());
    }
}
