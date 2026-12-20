package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefaultInvocationGate_getInvocationCounter_3_SBTest {

    @Test
    public void testGetInvocationCounter() throws Exception {
        // Create a fresh gate and verify the default counter value.
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Initial invocation counter should be 0", 0L, gate.getInvocationCounter());

        // Use reflection to manipulate the private 'invocationCounter' field.
        Field counterField = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
        counterField.setAccessible(true);
        long expected = 12345L;
        counterField.setLong(gate, expected);

        // Verify that getInvocationCounter() reflects the updated value.
        assertEquals("Invocation counter should reflect the value set via reflection",
                     expected, gate.getInvocationCounter());
    }
}
