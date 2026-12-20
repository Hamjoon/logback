package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getInvocationCounter_3_STest {

    @Test
    public void testGetInvocationCounter() {
        // Create a fresh gate – the counter should start at 0
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Initial counter must be zero", 0L, gate.getInvocationCounter());

        // Each successful call to isOpen() must increment the counter by one
        for (int i = 1; i <= 5; i++) {
            assertTrue("Gate should be open before it is closed", gate.isOpen());
            assertEquals("Counter should reflect number of successful isOpen() calls",
                    (long) i, gate.getInvocationCounter());
        }

        // Close the gate – further calls to isOpen() must return false and must NOT increment the counter
        gate.close();
        assertFalse("Gate must be closed after close()", gate.isOpen());

        long counterAfterClose = gate.getInvocationCounter();

        // Even if we call isOpen() again (it will return false), the counter must stay unchanged
        assertFalse("Gate remains closed on subsequent checks", gate.isOpen());
        assertEquals("Counter must not increase after the gate is closed",
                counterAfterClose, gate.getInvocationCounter());
    }
}
