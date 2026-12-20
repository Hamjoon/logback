package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleInvocationGateTest {

    /**
     * Verify that the default constructor uses the default increment of 60 seconds.
     * The first call with a time >= 0 should be allowed (returns false),
     * subsequent calls before the window expires should be blocked (returns true),
     * and a call exactly at the next window boundary should be allowed again.
     */
    @Test
    public void testDefaultConstructorUsesDefaultIncrement() {
        SimpleInvocationGate gate = new SimpleInvocationGate(); // uses DEFAULT_INCREMENT = 60 sec

        // first invocation at time 0 -> not too soon
        assertFalse("First call at time 0 should not be too soon", gate.isTooSoon(0L));

        // still within the 60‑second window -> should be too soon
        assertTrue("Second call within window should be too soon", gate.isTooSoon(30_000L));

        // exactly at the next allowed time (60 seconds) -> not too soon
        assertFalse("Call at window boundary should not be too soon", gate.isTooSoon(60_000L));

        // after the boundary, again blocked until another 60 seconds pass
        assertTrue("Call just after boundary should be too soon", gate.isTooSoon(60_001L));
    }

    /**
     * The method must always return false when the supplied time is -1,
     * irrespective of the internal state.
     */
    @Test
    public void testIsTooSoonWithNegativeOne() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildByMilliseconds(10));

        // prime the gate so that it has a non‑zero next value
        assertFalse(gate.isTooSoon(0L));

        // now test the special sentinel value
        assertFalse("isTooSoon(-1) must always return false", gate.isTooSoon(-1L));
        assertFalse("Repeated -1 should still return false", gate.isTooSoon(-1L));
    }

    /**
     * With a custom small increment we can easily verify the sliding window behaviour.
     */
    @Test
    public void testIsTooSoonUpdatesWindowCorrectly() {
        Duration inc = Duration.buildByMilliseconds(100); // 100 ms window
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);

        // first call at t=0 -> allowed
        assertFalse(gate.isTooSoon(0L));

        // any call before t=100 should be blocked
        assertTrue(gate.isTooSoon(50L));
        assertTrue(gate.isTooSoon(99L));

        // exactly at the next boundary -> allowed again and window moves forward
        assertFalse(gate.isTooSoon(100L));

        // now the window is [100,200). Calls inside should be blocked.
        assertTrue(gate.isTooSoon(150L));

        // after the window expires
        assertFalse(gate.isTooSoon(200L));
    }

    /**
     * Concurrency test: when two threads invoke {@code isTooSoon} with the same
     * timestamp, only one thread should obtain the “not too soon” (false) result,
     * the other must see “too soon” (true). This validates the compare‑and‑set
     * logic.
     */
    @Test
    public void testConcurrentCallsOnlyOnePasses() throws Exception {
        final SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildByMilliseconds(1000));

        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch start = new CountDownLatch(1);
        final List<Boolean> results = Collections.synchronizedList(new ArrayList<>());

        Runnable task = () -> {
            ready.countDown();               // signal that this thread is ready
            try {
                start.await();               // wait for the go‑signal
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            boolean r = gate.isTooSoon(0L);
            results.add(r);
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);
        executor.submit(task);
        executor.submit(task);

        // Wait until both threads are ready, then release them simultaneously
        ready.await();
        start.countDown();

        // Give the tasks a moment to finish
        executor.shutdown();
        assertTrue("Executor did not terminate in time", executor.awaitTermination(2, TimeUnit.SECONDS));

        // Exactly two results must have been recorded
        assertEquals("Two results expected", 2, results.size());

        // One false (not too soon) and one true (too soon)
        long falseCount = results.stream().filter(b -> !b).count();
        long trueCount  = results.stream().filter(b -> b).count();

        assertEquals("Exactly one thread should get false", 1, falseCount);
        assertEquals("Exactly one thread should get true", 1, trueCount);

        // After the race, the gate should be in the “blocked” state for time 0
        assertTrue("Subsequent call at same time should be too soon", gate.isTooSoon(0L));

        // After the window expires, it should allow again
        assertFalse("Call after window expires should not be too soon", gate.isTooSoon(1000L));
    }

    /**
     * Verify that the gate behaves correctly when the supplied time is far
     * ahead of the current window (e.g., a large jump forward). The gate should
     * reset the window based on the new timestamp.
     */
    @Test
    public void testLargeJumpForwardResetsWindow() {
        Duration inc = Duration.buildByMilliseconds(200);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);

        // First call at t=0 -> allowed
        assertFalse(gate.isTooSoon(0L));

        // Jump far ahead
        long farFuture = 10_000L;
        assertFalse("Large jump forward should be treated as a fresh window", gate.isTooSoon(farFuture));

        // Calls just after the new window should be blocked
        assertTrue(gate.isTooSoon(farFuture + 50L));

        // At the new boundary it should be allowed again
        assertFalse(gate.isTooSoon(farFuture + 200L));
    }
}
