package ch.qos.logback.core.util;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getMask_2_SBTest {

    @Test
    public void testGetMask() throws Exception {
        // Create a new gate and verify the default mask is zero
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Default mask should be 0", 0L, gate.getMask());

        // Use reflection to modify the private 'mask' field (since there is no public setter)
        long expectedMask = 0xFFFFFFFFL; // a non‑trivial mask value
        Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        maskField.setLong(gate, expectedMask);

        // Verify that getMask now returns the value we set via reflection
        assertEquals("Mask after reflective set should match the value provided",
                expectedMask, gate.getMask());
    }
}
