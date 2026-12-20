package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getInvocationCounter_3_STest {

    @Test
    public void testGetInvocationCounter() {
        // Create a new gate instance
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Initially the counter should be zero
        assertEquals(0L, gate.getInvocationCounter());

        // Open the gate so that tryEnter() can succeed
        gate.open();
        assertTrue(gate.isOpen());

        // Each successful tryEnter() must increment the counter
        assertTrue(gate.tryEnter());
        assertEquals(1L, gate.getInvocationCounter());

        assertTrue(gate.tryEnter());
        assertEquals(2L, gate.getInvocationCounter());

        // Close the gate – subsequent tryEnter() calls must fail and not affect the counter
        gate.close();
        assertFalse(gate.isOpen());

        assertFalse(gate.tryEnter());
        assertEquals(2L, gate.getInvocationCounter());
    }
}
