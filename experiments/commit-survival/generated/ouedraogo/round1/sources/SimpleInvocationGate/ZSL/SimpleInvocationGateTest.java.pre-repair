package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleInvocationGate}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with default and custom {@link Duration}s.</li>
 *   <li>Correct handling of the special {@code -1} time value.</li>
 *   <li>State transition of {@code atomicNext} on first, subsequent and
 *       later invocations.</li>
 *   <li>Behaviour with a custom increment.</li>
 *   <li>Concurrent calls – only a single thread may pass the gate
 *       for a given time window.</li>
 * </ul>
 */
public class SimpleInvocationGateTest {

    /**
     * When {@code currentTime} is {@code -1} the gate must never reject
     * the call and must not modify the internal state.
     */
    @Test
    public void testIsTooSoonReturnsFalseWhenTimeUnavailable() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        long before = gate.atomicNext.get();
        boolean result = gate.isTooSoon(-1L);
        long after = gate.atomicNext.get();

        assertFalse("Gate should return false for time -1", result);
        assertEquals("atomicNext must stay unchanged for time -1", before, after);
    }

    /**
     * The first call with a time >= 0 should succeed (return {@code false})
     * and set {@code atomicNext} to {@code currentTime + increment}.
     */
    @Test
    public void testInitialInvocationAllowsAndUpdatesNext() {
        SimpleInvocationGate gate = new SimpleInvocationGate(); // default 60 s
        long now = 1_000L; // 1 second

        boolean firstResult = gate.isTooSoon(now);
        long expectedNext = now + SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds();

        assertFalse("First call should not be too soon", firstResult);
        assertEquals("atomicNext should be set to now + increment", expectedNext, gate.atomicNext.get());
    }

    /**
     * A second call with a timestamp that is still before {@code atomicNext}
     * must be rejected (return {@code true}).
     */
    @Test
    public void testSubsequentInvocationWithinIncrementIsTooSoon() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        long now = 5_000L; // 5 s

        // first call – allowed
        assertFalse(gate.isTooSoon(now));

        // second call – same timestamp, still within the 60 s window
        assertTrue("Second call within increment should be too soon", gate.isTooSoon(now));
    }

    /**
     * After the window defined by {@code increment} has passed,
     * a new call must be allowed again.
     */
    @Test
    public void testInvocationAfterIncrementExpiresAllowsAgain() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        long start = 10_000L; // 10 s

        // first call – allowed
        assertFalse(gate.isTooSoon(start));

        // call after the increment (60 s) has elapsed
        long later = start + SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds() + 1;
        assertFalse("Call after the increment window should be allowed", gate.isTooSoon(later));
    }

    /**
     * Verify that a custom {@link Duration} is honoured.
     */
    @Test
    public void testCustomIncrement() {
        Duration customInc = Duration.buildBySeconds(2); // 2 s = 2000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(customInc);

        long now = 100L;
        assertFalse(gate.isTooSoon(now)); // first call allowed
        long expectedNext = now + customInc.getMilliseconds();
        assertEquals(expectedNext, gate.atomicNext.get());

        // still within 2 s → too soon
        assertTrue(gate.isTooSoon(now + 1_500));

        // after 2 s → allowed again
        assertFalse(gate.isTooSoon(now + 2_001));
    }

    /**
     * Simulate two threads invoking {@code isTooSoon} with the same timestamp.
     * Exactly one thread must obtain the gate (receive {@code false}),
     * the other must be rejected (receive {@code true}).
     */
    @Test
    public void testConcurrentCallsOnlyOneAllowed() throws Exception {
        final SimpleInvocationGate gate = new SimpleInvocationGate();
        final long sharedTime = 123_456L;

        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch start = new CountDownLatch(1);
        final boolean[] results = new boolean[2];

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < 2; i++) {
                final int idx = i;
                executor.submit(() -> {
                    ready.countDown();          // signal that this thread is ready
                    try {
                        start.await();          // wait for the go‑signal
                    } catch (InterruptedException ignored) { }
                    results[idx] = gate.isTooSoon(sharedTime);
                });
            }

            // Wait until both threads are ready
            assertTrue("Threads did not become ready in time", ready.await(2, TimeUnit.SECONDS));

            // Release both threads simultaneously
            start.countDown();

            // Give them a moment to finish
            executor.shutdown();
            assertTrue("Threads did not finish in time", executor.awaitTermination(2, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }

        // Exactly one false (allowed) and one true (rejected)
        int falseCount = 0;
        int trueCount = 0;
        for (boolean r : results) {
            if (r) trueCount++; else falseCount++;
        }

        assertEquals("Exactly one thread should be allowed", 1, falseCount);
        assertEquals("Exactly one thread should be rejected", 1, trueCount);
    }
}
