package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultInvocationGate#getMask()}.
 *
 * The test verifies the initial value of the mask and that the
 * {@code getMask()} method returns the value that is stored in the
 * private {@code mask} field. The field is modified via reflection
 * because {@code DefaultInvocationGate} does not expose a public
 * mutator for the mask in the current Logback version.
 */
public class DefaultInvocationGate_getMask_2_SBTest {

    @Test
    public void testGetMask() {
        // Create a fresh instance – the mask should be initialised to the
        // default value used by DefaultInvocationGate (currently 15).
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Initial mask should be 15", 15L, gate.getMask());

        // Define a non‑trivial mask value.
        long expectedMask = 0x1234_5678_ABCD_EFL; // valid long literal

        // Use reflection to set the private 'mask' field.
        try {
            Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
            maskField.setAccessible(true);
            maskField.setLong(gate, expectedMask);
        } catch (Exception e) {
            fail("Unable to set mask via reflection: " + e);
        }

        // Verify that getMask() now returns the value we injected.
        assertEquals("getMask() should return the value set via reflection",
                     expectedMask, gate.getMask());
    }
}
