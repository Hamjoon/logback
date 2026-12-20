package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefaultInvocationGate_getMask_2_SBTest {

    @Test
    public void testGetMask() throws Exception {
        // Create an instance of the class under test
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Verify the default mask value (expected to be 0)
        assertEquals(0L, gate.getMask());

        // Use reflection to modify the private 'mask' field
        Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        long expectedMask = 0xA5A5A5A5A5A5A5A5L;
        maskField.setLong(gate, expectedMask);

        // Verify that getMask() returns the value we set via reflection
        assertEquals(expectedMask, gate.getMask());
    }
}
