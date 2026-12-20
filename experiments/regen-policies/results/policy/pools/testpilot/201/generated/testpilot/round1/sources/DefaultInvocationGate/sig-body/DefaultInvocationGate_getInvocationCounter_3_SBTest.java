package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class DefaultInvocationGate_getInvocationCounter_3_SBTest {

    @Test
    public void testGetInvocationCounter() {
        // Create a fresh instance – the counter should start at 0
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Initial counter should be zero", 0L, gate.getInvocationCounter());

        // Use reflection to set the private field to a known value
        try {
            Field counterField = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
            counterField.setAccessible(true);
            counterField.setLong(gate, 12345L);
        } catch (Exception e) {
            fail("Unable to set invocationCounter via reflection: " + e);
        }

        // Verify that the getter returns the value we injected
        assertEquals("Getter should return the value set via reflection", 12345L, gate.getInvocationCounter());
    }
}
