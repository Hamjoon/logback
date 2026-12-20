package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    @Test
    public void testInitialAndSubsequentDelays() {
        long initial = 100L;
        long subsequent = 200L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first call should return the initial delay
        assertEquals("First call should return the initial delay", initial, fd.nextDelay());

        // subsequent calls should all return the subsequent delay
        assertEquals("Second call should return the subsequent delay", subsequent, fd.nextDelay());
        assertEquals("Third call should still return the subsequent delay", subsequent, fd.nextDelay());
    }

    @Test
    public void testIntConstructorUsesSameDelayForAllCalls() {
        int delay = 42;
        FixedDelay fd = new FixedDelay(delay);

        // All calls should return the same delay value
        assertEquals(delay, fd.nextDelay());
        assertEquals(delay, fd.nextDelay());
        assertEquals(delay, fd.nextDelay());
    }

    @Test
    public void testZeroDelays() {
        FixedDelay fd = new FixedDelay(0L, 0L);

        // Zero delay should be returned every time
        assertEquals(0L, fd.nextDelay());
        assertEquals(0L, fd.nextDelay());
        assertEquals(0L, fd.nextDelay());
    }

    @Test
    public void testNegativeDelays() {
        long initial = -5L;
        long subsequent = -10L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // Verify that negative values are handled exactly like positive ones
        assertEquals(initial, fd.nextDelay());
        assertEquals(subsequent, fd.nextDelay());
        assertEquals(subsequent, fd.nextDelay());
    }

    @Test
    public void testLargeDelayValues() {
        long initial = Long.MAX_VALUE;
        long subsequent = Long.MAX_VALUE - 1;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("Initial call should return Long.MAX_VALUE", initial, fd.nextDelay());
        assertEquals("Subsequent call should return Long.MAX_VALUE - 1", subsequent, fd.nextDelay());
        assertEquals("Further calls should continue returning Long.MAX_VALUE - 1", subsequent, fd.nextDelay());
    }

    @Test
    public void testSubsequentDelayRemainsConstantAfterMultipleCalls() {
        FixedDelay fd = new FixedDelay(10L, 20L);

        // First call: initial
        assertEquals(10L, fd.nextDelay());

        // Call many times and ensure the value never changes from the subsequent delay
        for (int i = 0; i < 10; i++) {
            assertEquals("Subsequent delay should stay constant", 20L, fd.nextDelay());
        }
    }

    @Test
    public void testIntConstructorWithDifferentValuesViaCasting() {
        // Ensure the int constructor correctly forwards the value to the long constructor
        int delay = Integer.MAX_VALUE;
        FixedDelay fd = new FixedDelay(delay);

        // The int value should be widened to a long without loss
        assertEquals((long) delay, fd.nextDelay());
        assertEquals((long) delay, fd.nextDelay());
    }

    @Test
    public void testBehaviorWhenInitialEqualsSubsequent() {
        long value = 12345L;
        FixedDelay fd = new FixedDelay(value, value);

        // All calls should return the same value regardless of how many times nextDelay() is invoked
        for (int i = 0; i < 5; i++) {
            assertEquals("When initial == subsequent, every call returns the same value", value, fd.nextDelay());
        }
    }
}
