package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleInvocationGate}.
 */
public class SimpleInvocationGateTest {

    /**
     * Verify that a sentinel value of {@code -1} never blocks
     * and does not modify the internal {@code atomicNext}.
     */
    @Test
    public void testIsTooSoonWithNegativeOne() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // initial state must be 0
        assertEquals(0L, gate.atomicNext.get());

        boolean result = gate.isTooSoon(-1L);
        assertFalse("isTooSoon(-1) must return false", result);
        // state must stay unchanged
        assertEquals(0L, gate.atomicNext.get());
    }

    /**
     * When {@code currentTime} is smaller than the stored {@code next},
     * the method must return {@code true} (i.e. “too soon”) and must not
     * modify the stored value.
     */
    @Test
    public void testIsTooSoonWhenCurrentTimeLessThanNext() {
        Duration inc = Duration.buildByMilliseconds(100);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);

        // First call will set the next to 0 + 100 = 100
        assertFalse(gate.isTooSoon(0L));
        assertEquals(100L, gate.atomicNext.get());

        // Now call with a time that is before the stored next
        assertTrue(gate.isTooSoon(50L));
        // The stored next must stay the same
        assertEquals(100L, gate.atomicNext.get());
    }

    /**
     * Normal (single‑thread) successful path:
     * {@code currentTime >= next} and the CAS succeeds.
     * The method must return {@code false} and update {@code atomicNext}
     * to {@code currentTime + increment}.
     */
    @Test
    public void testIsTooSoonSuccessSetsNext() {
        Duration inc = Duration.buildBySeconds(2); // 2000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);

        // atomicNext starts at 0
        assertEquals(0L, gate.atomicNext.get());

        // currentTime (0) >= 0, CAS should succeed
        boolean result = gate.isTooSoon(0L);
        assertFalse("First successful call must return false", result);
        assertEquals(2000L, gate.atomicNext.get());

        // a later call that is still before the stored next must be true
        assertTrue(gate.isTooSoon(1500L));
        // stored next unchanged
        assertEquals(2000L, gate.atomicNext.get());
    }

    /**
     * Concurrent scenario where two threads invoke {@code isTooSoon}
     * with the same {@code currentTime}. Exactly one thread should
     * succeed in the CAS (return {@code false}), the other must see the
     * CAS fail and return {@code true}. After both calls the stored
     * {@code atomicNext} must equal {@code currentTime + increment}.
     */
    @Test
    public void testIsTooSoonConcurrentFailure() throws Exception {
        final Duration inc = Duration.buildByMilliseconds(10);
        final SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        final long currentTime = 0L;

        // Latch to make both threads start the check at the same moment
        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch go = new CountDownLatch(1);

        Callable<Boolean> task = () -> {
            ready.countDown();          // signal ready
            go.await();                // wait for the go‑signal
            return gate.isTooSoon(currentTime);
        };

        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<Boolean> f1 = exec.submit(task);
        Future<Boolean> f2 = exec.submit(task);

        // Wait until both threads are ready
        ready.await();
        // Release them simultaneously
        go.countDown();

        boolean r1 = f1.get();
        boolean r2 = f2.get();

        // Exactly one false (successful) and one true (failed CAS)
        assertTrue("One thread must succeed (false)", (!r1 && r2) || (r1 && !r2));

        // The stored next must be currentTime + increment
        assertEquals(currentTime + inc.getMilliseconds(), gate.atomicNext.get());

        exec.shutdownNow();
    }

    /**
     * Verify that the default constructor uses the documented default
     * increment of 60 seconds.
     */
    @Test
    public void testDefaultConstructorUsesDefaultIncrement() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertEquals(SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds(),
                     gate.increment.getMilliseconds());
    }

    /**
     * Verify that a custom {@link Duration} built via the static factory
     * methods works correctly.
     */
    @Test
    public void testCustomDurationUsingFactoryMethods() {
        // 1 minute = 60 000 ms
        Duration oneMinute = Duration.buildByMinutes(1);
        SimpleInvocationGate gate = new SimpleInvocationGate(oneMinute);

        assertEquals(60_000L, gate.increment.getMilliseconds());

        // First call should succeed (return false) and set next = 0 + 60 000
        assertFalse(gate.isTooSoon(0L));
        assertEquals(60_000L, gate.atomicNext.get());

        // Call with a time before the stored next must be true
        assertTrue(gate.isTooSoon(30_000L));
    }
}
