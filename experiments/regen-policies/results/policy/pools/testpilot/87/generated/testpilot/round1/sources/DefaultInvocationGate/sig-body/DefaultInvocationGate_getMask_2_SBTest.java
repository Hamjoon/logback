package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getMask_2_SBTest {

    @Test
    public void testGetMask() {
        // Create a new gate and verify the default mask is zero
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Default mask should be 0", 0L, gate.getMask());

        // Change the mask using the public setter (if available) and verify getMask reflects the change
        long expectedMask = 0xFFFFFFFFL; // a non‑trivial mask value
        gate.setMask(expectedMask);
        assertEquals("Mask after setMask should match the value provided", expectedMask, gate.getMask());
    }
}
