package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link DefaultInvocationGate#isTooSoon(long)}.
 *
 * The original test used a non‑existent {@code setInvocationInterval(long)} method.
 * This version sets the {@code invocationInterval} field via reflection, which works
 * regardless of the visibility or existence of a public setter.
 */
public class DefaultInvocationGate_isTooSoon_1_STest {

    /**
     * Helper that injects the desired interval into a {@link DefaultInvocationGate}
     * instance using reflection.
     *
     * @param gate     the gate whose interval should be set
     * @param interval the interval in milliseconds
     */
    private static void setInvocationInterval(DefaultInvocationGate gate, long interval) {
        try {
            Field intervalField = DefaultInvocationGate.class.getDeclaredField("invocationInterval");
            intervalField.setAccessible(true);
            intervalField.setLong(gate, interval);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set invocation interval via reflection", e);
        }
    }

    @Test
    public void testIsTooSoon() {
        // Gate with a non‑zero interval
        DefaultInvocationGate gate = new DefaultInvocationGate();
        setInvocationInterval(gate, 1000L); // 1 second

        long base = 10_000L;

        // First call – not too soon, should return false and record the time
        assertFalse("First invocation should not be considered too soon", gate.isTooSoon(base));

        // A call 500 ms later – still within the interval, should be too soon
        assertTrue("Invocation 500 ms later should be too soon", gate.isTooSoon(base + 500L));

        // A call exactly 1000 ms later – interval elapsed, should not be too soon
        assertFalse("Invocation exactly after the interval should not be too soon", gate.isTooSoon(base + 1000L));

        // A call after the interval has passed again – should be allowed
        assertFalse("Invocation after the interval has passed again should not be too soon", gate.isTooSoon(base + 2000L));

        // Gate with zero interval – should never be considered too soon
        DefaultInvocationGate zeroIntervalGate = new DefaultInvocationGate();
        setInvocationInterval(zeroIntervalGate, 0L);

        assertFalse("Gate with zero interval should never be too soon (first call)",
                zeroIntervalGate.isTooSoon(1L));
        assertFalse("Gate with zero interval should never be too soon (subsequent call)",
                zeroIntervalGate.isTooSoon(2L));
    }
}
