package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getMask_2_STest {

    @Test
    public void testGetMask() {
        // Create a new gate – the default mask should be 0L
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Default mask should be 0", 0L, gate.getMask());

        // Change the mask to a known value and verify that getMask returns it
        long newMask = 0x12345678L;
        gate.setMask(newMask);
        assertEquals("Mask should reflect the value set via setMask()", newMask, gate.getMask());

        // Test with another value, including a negative long to ensure sign handling
        long anotherMask = -0x1L; // all bits set
        gate.setMask(anotherMask);
        assertEquals("Mask should correctly store negative long values", anotherMask, gate.getMask());
    }
}
