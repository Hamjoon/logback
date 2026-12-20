package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultInvocationGate#getInvocationCounter()}.
 */
public class DefaultInvocationGate_getInvocationCounter_3_SBTest {

    @Test
    public void testGetInvocationCounter() throws Exception {
        // Create a fresh gate instance.
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // By contract the counter should start at zero.
        assertEquals("Initial invocation counter should be 0", 0L, gate.getInvocationCounter());

        // Use reflection to manipulate the private 'invocationCounter' field.
        Field counterField = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
        counterField.setAccessible(true);
        long expected = 123L;
        counterField.setLong(gate, expected);

        // Verify that the getter reflects the injected value.
        assertEquals("Getter should return the value set via reflection", expected, gate.getInvocationCounter());
    }
}
