package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getMask_2_STest {

    @Test
    public void testGetMask() {
        // Verify that the mask supplied via the three‑argument constructor is returned correctly.
        long expectedMask = 0x1234_5678_9ABC_DEF0L;
        DefaultInvocationGate gateWithMask = new DefaultInvocationGate(expectedMask, 0L, 0L);
        assertEquals("Mask set via constructor should be returned by getMask()", 
                     expectedMask, gateWithMask.getMask());

        // Verify that the default constructor yields a mask of 0L.
        DefaultInvocationGate defaultGate = new DefaultInvocationGate();
        assertEquals("Default constructor should initialise mask to 0", 
                     0L, defaultGate.getMask());

        // Verify that a different mask supplied via the constructor is reflected by getMask().
        long newMask = 0x0FED_CBA9_8765_4321L;
        DefaultInvocationGate gateWithNewMask = new DefaultInvocationGate(newMask, 0L, 0L);
        assertEquals("Mask set via constructor with new value should be returned by getMask()", 
                     newMask, gateWithNewMask.getMask());
    }
}
