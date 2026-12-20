package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    /*** 1. Public method signatures ***/
    // Constructors:
    //   public FixedDelay(long initialDelay, long subsequentDelay)
    //   public FixedDelay(int delay)
    // Method:
    //   public long nextDelay()

    /*** 2. Basic functionality tests ***/

    // Verify that the two‑argument constructor returns the initial delay first,
    // then always returns the subsequent delay.
    @Test
    public void testNextDelay_TwoArgConstructor() {
        long initial = 100L;
        long subsequent = 200L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first call should return the initial delay
        assertEquals("First call should return the initial delay", initial, fd.nextDelay());

        // any subsequent call should return the subsequent delay
        for (int i = 0; i < 5; i++) {
            assertEquals("Subsequent calls should return the subsequent delay", subsequent, fd.nextDelay());
        }
    }

    // Verify that the one‑argument constructor behaves like a fixed delay
    // (initial == subsequent).
    @Test
    public void testNextDelay_OneArgConstructor() {
        int delay = 42;
        FixedDelay fd = new FixedDelay(delay);

        // All calls should return the same value
        for (int i = 0; i < 4; i++) {
            assertEquals("All calls should return the same fixed delay", delay, fd.nextDelay());
        }
    }

    /*** 3. Edge‑case and exception‑handling tests ***/

    // Zero delay values – should be returned unchanged.
    @Test
    public void testZeroDelays() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        for (int i = 0; i < 3; i++) {
            assertEquals("Zero delay should be returned", 0L, fd.nextDelay());
        }
    }

    // Negative delays – the class does not guard against them, so they should be
    // propagated as‑is.
    @Test
    public void testNegativeDelays() {
        long initial = -10L;
        long subsequent = -20L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("First call should return the negative initial delay", initial, fd.nextDelay());
        for (int i = 0; i < 3; i++) {
            assertEquals("Subsequent calls should return the negative subsequent delay", subsequent, fd.nextDelay());
        }
    }

    // Very large values (including Long.MAX_VALUE) – ensure no overflow occurs
    // inside the class (the class simply stores the values).
    @Test
    public void testLargeDelays() {
        long initial = Long.MAX_VALUE - 1;
        long subsequent = Long.MAX_VALUE;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertEquals("First call should return the large initial delay", initial, fd.nextDelay());
        for (int i = 0; i < 2; i++) {
            assertEquals("Subsequent calls should return Long.MAX_VALUE", subsequent, fd.nextDelay());
        }
    }

    // Verify that the one‑argument constructor correctly promotes an int to long
    // and that overflow of the int argument behaves as Java's standard conversion.
    @Test
    public void testOneArgConstructorIntOverflow() {
        int overflowed = Integer.MAX_VALUE; // 2^31‑1, still positive
        FixedDelay fd = new FixedDelay(overflowed);
        for (int i = 0; i < 2; i++) {
            assertEquals("Delay should match the int value promoted to long", (long) overflowed, fd.nextDelay());
        }

        int negativeOverflow = Integer.MIN_VALUE; // -2^31
        FixedDelay fdNeg = new FixedDelay(negativeOverflow);
        for (int i = 0; i < 2; i++) {
            assertEquals("Delay should match the negative int value promoted to long",
                    (long) negativeOverflow, fdNeg.nextDelay());
        }
    }

    // Ensure that multiple instances maintain independent state.
    @Test
    public void testMultipleInstancesIndependence() {
        FixedDelay fd1 = new FixedDelay(5L, 10L);
        FixedDelay fd2 = new FixedDelay(7L, 14L);

        // First calls – each instance returns its own initial value
        assertEquals(5L, fd1.nextDelay());
        assertEquals(7L, fd2.nextDelay());

        // Second calls – each instance returns its own subsequent value
        assertEquals(10L, fd1.nextDelay());
        assertEquals(14L, fd2.nextDelay());

        // Further calls – still independent
        assertEquals(10L, fd1.nextDelay());
        assertEquals(14L, fd2.nextDelay());
    }

    // Use Hamcrest matcher to demonstrate alternative assertion style for readability.
    @Test
    public void testHamcrestMatcherStyle() {
        FixedDelay fd = new FixedDelay(3L, 6L);
        assertThat("First delay should be 3", fd.nextDelay(), is(3L));
        assertThat("Subsequent delays should be 6", fd.nextDelay(), is(6L));
        assertThat("Further delays should stay 6", fd.nextDelay(), is(6L));
    }
}
