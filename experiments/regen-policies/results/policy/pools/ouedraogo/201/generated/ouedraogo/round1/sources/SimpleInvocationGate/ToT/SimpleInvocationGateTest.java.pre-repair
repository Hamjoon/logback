package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleInvocationGate}.
 *
 * The tests cover:
 * <ul>
 *   <li>Special sentinel value {@code -1} (TIME_UNAVAILABLE) handling.</li>
 *   <li>First invocation (gate is open) and the side‑effect of setting the next deadline.</li>
 *   <li>Repeated invocations within the configured duration (gate stays closed).</li>
 *   <li>Invocations after the deadline has passed (gate re‑opens).</li>
 *   <li>Custom increment values.</li>
 *   <li>Concurrent calls – only one thread may acquire the gate per interval.</li>
 * </ul>
 */
public class SimpleInvocationGateTest {

    /**
     * The {@code isTooSoon} contract states that {@code -1} (TIME_UNAVAILABLE)
     * must always return {@code false}, irrespective of internal state.
     */
    @Test
    public void testTimeUnavailableAlwaysReturnsFalse() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse("TIME_UNAVAILABLE (-1) should never be considered \"too soon\"",
                gate.isTooSoon(-1L));
        // Call again to ensure the result is stable even after the gate has been used.
        gate.isTooSoon(0L); // first normal call, should set a deadline
        assertFalse("TIME_UNAVAILABLE (-1) should still be false after gate usage",
                gate.isTooSoon(-1L));
    }

    /**
     * The very first call with a non‑negative {@code currentTime} must succeed
     * (return {@code false}) because {@code atomicNext} is initially {@code 0}.
     * The call also updates the internal deadline to {@code currentTime + increment}.
     */
    @Test
    public void testFirstCallOpensGate() {
        SimpleInvocationGate gate = new SimpleInvocationGate(); // default 60 s increment
        long now = 1000L; // arbitrary positive timestamp in ms
        assertFalse("First call should not be \"too soon\"",
                gate.isTooSoon(now));

        // A second call with a timestamp still inside the 60 s window must be blocked.
        long stillInsideWindow = now + 30_000L; // 30 seconds later
        assertTrue("Second call within increment should be \"too soon\"",
                gate.isTooSoon(stillInsideWindow));
    }

    /**
     * After the configured duration has elapsed, the gate must open again.
     */
    @Test
    public void testGateReopensAfterIncrement() {
        Duration inc = Duration.buildBySeconds(2); // 2 s increment
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        long start = 5_000L; // ms

        // first acquisition
        assertFalse(gate.isTooSoon(start));

        // still inside the 2‑second window → blocked
        assertTrue(gate.isTooSoon(start + 1_000L));

        // after the window has passed → open again
        assertFalse(gate.isTooSoon(start + 2_500L));
    }

    /**
     * Verify that a custom {@link Duration} is respected.
     */
    @Test
    public void testCustomIncrementIsHonoured() {
        Duration custom = Duration.buildByMilliseconds(250); // 250 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(custom);
        long t0 = 0L;

        // first call opens the gate
        assertFalse(gate.isTooSoon(t0));

        // 200 ms later → still too soon
        assertTrue(gate.isTooSoon(t0 + 200L));

        // 260 ms later → beyond the 250 ms increment, gate re‑opens
        assertFalse(gate.isTooSoon(t0 + 260L));
    }

    /**
     * Simulate two threads calling {@code isTooSoon} concurrently with the same
     * {@code currentTime}. Exactly one should obtain the gate (return {@code false})
     * and the other must be rejected (return {@code true}).
     */
    @Test
    public void testConcurrentCallsOnlyOneSucceeds() throws Exception {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildBySeconds(5));
        final long sharedNow = 10_000L;

        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch start = new CountDownLatch(1);
        final boolean[] results = new boolean[2];
        final Thread[] threads = new Thread[2];

        for (int i = 0; i < 2; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                ready.countDown();            // signal that this thread is ready
                try {
                    start.await();           // wait for the go‑signal
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                results[idx] = gate.isTooSoon(sharedNow);
            });
            threads[i].start();
        }

        // Wait until both threads are ready
        ready.await();
        // Release them simultaneously
        start.countDown();

        // Join to ensure both have finished
        for (Thread t : threads) {
            t.join();
        }

        // Exactly one thread should have observed the gate as open (false)
        int falseCount = 0;
        int trueCount = 0;
        for (boolean r : results) {
            if (r) {
                trueCount++;
            } else {
                falseCount++;
            }
        }
        assertEquals("Exactly one thread must acquire the gate", 1, falseCount);
        assertEquals("The other thread must be rejected", 1, trueCount);
    }

    /**
     * Edge‑case: a very large {@code currentTime} that would cause overflow when
     * adding the increment. The implementation uses {@code long} arithmetic,
     * so overflow wraps around; the test simply ensures that no exception is thrown
     * and the method returns a deterministic boolean.
     */
    @Test
    public void testOverflowDoesNotThrow() {
        Duration inc = Duration.buildByMilliseconds(Long.MAX_VALUE);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        long hugeNow = Long.MAX_VALUE - 10; // close to overflow

        // First call should succeed (return false) and must not throw
        boolean first = gate.isTooSoon(hugeNow);
        assertFalse("First call with huge timestamp should not be \"too soon\"", first);

        // Second call with the same timestamp (still before overflowed deadline) should be blocked
        boolean second = gate.isTooSoon(hugeNow);
        assertTrue("Second call with same huge timestamp should be \"too soon\"", second);
    }
}
