package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit4 test suite for {@link SimpleInvocationGate}.
 */
public class SimpleInvocationGateTest {

    /**
     * Verify that the default constructor uses the default increment of 60 seconds.
     */
    @Test
    public void defaultConstructorUsesDefaultIncrement() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // The default increment is 60 seconds = 60,000 ms
        long expectedIncrement = SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds();
        assertEquals(60_000L, expectedIncrement);
        // The first call must be allowed (returns false → not too soon)
        assertFalse(gate.isTooSoon(0L));
        // A call within the 60‑second window must be rejected
        assertTrue(gate.isTooSoon(30_000L));
        // After the window expires the gate should allow again
        assertFalse(gate.isTooSoon(60_001L));
    }

    /**
     * Verify that a custom increment is honoured.
     */
    @Test
    public void customIncrementIsRespected() {
        Duration increment = Duration.buildBySeconds(10); // 10 000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(increment);

        // First call – allowed
        assertFalse(gate.isTooSoon(100L));

        // Within the 10‑second window – rejected
        assertTrue(gate.isTooSoon(5_000L));

        // Exactly at the boundary – allowed (because currentTime >= next triggers a new window)
        assertFalse(gate.isTooSoon(10_100L));
    }

    /**
     * The special value {@code -1} must always be treated as “time unavailable”
     * and therefore never be considered “too soon”.
     */
    @Test
    public void negativeOneIsNeverTooSoon() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse(gate.isTooSoon(-1L));
        // Re‑invoke to ensure the state is unchanged
        assertFalse(gate.isTooSoon(-1L));
    }

    /**
     * The first invocation when the internal “next” value is 0 must succeed
     * (i.e. return {@code false}) and set the next deadline correctly.
     */
    @Test
    public void firstInvocationSetsNextAndReturnsFalse() {
        Duration inc = Duration.buildBySeconds(5); // 5 000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);

        long now = 1_000L;
        assertFalse(gate.isTooSoon(now));

        // The internal next should now be now + increment
        long expectedNext = now + inc.getMilliseconds();
        // Use reflection to read the private atomicNext (allowed for testing)
        try {
            java.lang.reflect.Field f = SimpleInvocationGate.class.getDeclaredField("atomicNext");
            f.setAccessible(true);
            AtomicLong atomicNext = (AtomicLong) f.get(gate);
            assertEquals(expectedNext, atomicNext.get());
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }
    }

    /**
     * Calls that occur before the deadline must be reported as “too soon”.
     */
    @Test
    public void callsBeforeDeadlineReturnTrue() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildBySeconds(20));
        long start = 0L;
        assertFalse(gate.isTooSoon(start));          // first call – allowed
        assertTrue(gate.isTooSoon(start + 10_000L)); // 10 s later – still within window
    }

    /**
     * Calls that occur after the deadline must be allowed again.
     */
    @Test
    public void callsAfterDeadlineReturnFalse() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildBySeconds(2));
        long start = 0L;
        assertFalse(gate.isTooSoon(start));                // allowed
        assertTrue(gate.isTooSoon(start + 1_000L));        // too soon
        assertFalse(gate.isTooSoon(start + 2_001L));       // after the 2‑second window
    }

    /**
     * Simulate two concurrent threads calling {@code isTooSoon} with the same
     * timestamp. Exactly one thread should obtain {@code false} (gate opened) and
     * the other should obtain {@code true} (gate closed).
     */
    @Test
    public void concurrentCallsOnlyOnePasses() throws Exception {
        final SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildBySeconds(30));
        final long sharedTime = 10_000L;

        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch start = new CountDownLatch(1);
        final AtomicInteger falseCount = new AtomicInteger(0);
        final AtomicInteger trueCount = new AtomicInteger(0);

        Runnable task = () -> {
            ready.countDown();          // signal that this thread is ready
            try {
                start.await();          // wait for the go‑signal
            } catch (InterruptedException ignored) { }
            boolean result = gate.isTooSoon(sharedTime);
            if (result) {
                trueCount.incrementAndGet();
            } else {
                falseCount.incrementAndGet();
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();

        // Wait until both threads are ready
        ready.await();
        // Release them simultaneously
        start.countDown();

        // Join both
        t1.join();
        t2.join();

        // Exactly one thread must have seen the gate as open (false)
        assertEquals(1, falseCount.get());
        // The other must have seen it as closed (true)
        assertEquals(1, trueCount.get());
    }

    /**
     * Verify that after a successful first call, a subsequent call with a later
     * timestamp that is still within the original window is rejected,
     * while a call that jumps past the original window is accepted.
     */
    @Test
    public void mixedSequenceBehaviour() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildBySeconds(15));
        long t0 = 0L;
        assertFalse(gate.isTooSoon(t0));        // open gate

        // Still within the 15‑second window
        assertTrue(gate.isTooSoon(t0 + 5_000L));

        // Jump ahead but still before the window expires – still rejected
        assertTrue(gate.isTooSoon(t0 + 14_999L));

        // After the window expires – gate opens again
        assertFalse(gate.isTooSoon(t0 + 15_001L));
    }
}
