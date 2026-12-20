package ch.qos.logback.core.util;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getMask_2_STest {

    /**
     * Helper that uses reflection to set the private {@code mask} field of
     * {@link DefaultInvocationGate}. The class under test does not expose a
     * public {@code setMask} method, so we manipulate the field directly.
     */
    private void setMaskViaReflection(DefaultInvocationGate gate, long value) throws Exception {
        Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        maskField.setLong(gate, value);
    }

    @Test
    public void testGetMask() throws Exception {
        // Create a new gate – the default mask should be 0L
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Default mask should be 0", 0L, gate.getMask());

        // Change the mask to a known value and verify that getMask returns it
        long newMask = 0x12345678L;
        setMaskViaReflection(gate, newMask);
        assertEquals("Mask should reflect the value set via reflection", newMask, gate.getMask());

        // Test with another value, including a negative long to ensure sign handling
        long anotherMask = -0x1L; // all bits set
        setMaskViaReflection(gate, anotherMask);
        assertEquals("Mask should correctly store negative long values", anotherMask, gate.getMask());
    }
}
