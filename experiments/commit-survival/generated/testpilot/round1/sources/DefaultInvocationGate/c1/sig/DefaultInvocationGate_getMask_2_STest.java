package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultInvocationGate#getMask()}.
 */
public class DefaultInvocationGate_getMask_2_STest {

    @Test
    public void testGetMask() throws Exception {
        // Normal period value
        int period = 7;
        DefaultInvocationGate gate = new DefaultInvocationGate(period);

        // Access the private 'mask' field via reflection
        Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        long expectedMask = maskField.getLong(gate);

        // Verify that getMask() returns the same value
        assertEquals("Mask should match the internal field value for period = " + period,
                expectedMask, gate.getMask());

        // Edge case: period = 0 (should result in a mask of 0)
        DefaultInvocationGate gateZero = new DefaultInvocationGate(0);
        long expectedZeroMask = maskField.getLong(gateZero);
        assertEquals("Mask should be 0 when period is 0", expectedZeroMask, gateZero.getMask());
    }
}
