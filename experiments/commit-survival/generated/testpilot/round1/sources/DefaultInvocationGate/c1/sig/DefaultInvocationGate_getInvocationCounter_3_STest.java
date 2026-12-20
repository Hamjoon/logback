package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getInvocationCounter_3_STest {

    @Test
    public void testGetInvocationCounter() {
        // Create a fresh gate instance.
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Initially the counter must be zero.
        assertEquals("Counter should start at 0", 0L, gate.getInvocationCounter());

        // Each call to isOpen() should increment the counter.
        assertTrue("First isOpen() call should return true", gate.isOpen());
        assertEquals("Counter should be 1 after one isOpen()", 1L, gate.getInvocationCounter());

        // Call a few more times and verify the counter increments accordingly.
        gate.isOpen();
        gate.isOpen();
        assertEquals("Counter should be 3 after three isOpen() calls", 3L, gate.getInvocationCounter());

        // Closing the gate does not affect the counter (it only prevents further opens).
        gate.close();
        assertEquals("Counter should remain unchanged after close()", 3L, gate.getInvocationCounter());
    }
}
