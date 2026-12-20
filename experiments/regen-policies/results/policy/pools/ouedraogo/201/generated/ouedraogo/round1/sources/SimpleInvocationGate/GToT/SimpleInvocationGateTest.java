package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleInvocationGate}.
 *
 * <p>The suite is built in four logical phases that mirror the “expert” workflow
 * described in the task:</p>
 *
 * <ul>
 *   <li>Listing of public API (constructors and {@code isTooSoon})</li>
 *   <li>Basic behavioural tests for each public method</li>
 *   <li>Identification of edge‑case / exception scenarios</li>
 *   <li>Targeted tests that exercise those edge cases</li>
 * </ul>
 *
 * <p>All tests use only the classes, constructors and methods that appear in the
 * supplied source code or the declared public API.</p>
 */
public class SimpleInvocationGateTest {

    /* -------------------------------------------------------------
     *  Public API of SimpleInvocationGate (extracted)
     * -------------------------------------------------------------
     *
     * Constructors
     *   SimpleInvocationGate()
     *   SimpleInvocationGate(Duration anIncrement)
     *
     * Methods
     *   boolean isTooSoon(long currentTime)
     *
     * ------------------------------------------------------------- */

    /*** 1. BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void defaultConstructor_usesDefaultIncrement() {
        SimpleInvocationGate gate = new SimpleInvocationGate(); // default 60 s
        long increment = SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds();

        // first call – should not be “too soon”
        assertFalse(gate.isTooSoon(0L));

        // immediate second call – should be “too soon”
        assertTrue(gate.isTooSoon(0L));

        // after the default increment has elapsed – should be allowed again
        assertFalse(gate.isTooSoon(increment));
    }

    @Test
    public void customIncrement_allowsOneInvocationPerInterval() {
        Duration oneSecond = Duration.buildBySeconds(1);
        SimpleInvocationGate gate = new SimpleInvocationGate(oneSecond);
        long inc = oneSecond.getMilliseconds();

        // first call at t = 1000 → allowed
        assertFalse(gate.isTooSoon(1000L));

        // same timestamp → blocked
        assertTrue(gate.isTooSoon(1000L));

        // after 1 s interval → allowed again
        assertFalse(gate.isTooSoon(1000L + inc));
    }

    @Test
    public void isTooSoon_negativeOneAlwaysReturnsFalse() {
        SimpleInvocationGate gate = new SimpleInvocationGate();

        // regardless of internal state, -1 must always be “not too soon”
        assertFalse(gate.isTooSoon(-1L));
        assertFalse(gate.isTooSoon(-1L));
        // even after a successful call
        gate.isTooSoon(0L);
        assertFalse(gate.isTooSoon(-1L));
    }

    /*** 2. EDGE‑CASE & EXCEPTION SCENARIOS ***/

    @Test
    public void zeroIncrementNeverBlocks() {
        Duration zero = Duration.buildByMilliseconds(0);
        SimpleInvocationGate gate = new SimpleInvocationGate(zero);

        // With a zero increment the gate never advances; every call should be allowed.
        assertFalse(gate.isTooSoon(0L));
        assertFalse(gate.isTooSoon(0L));
        assertFalse(gate.isTooSoon(123456L));
    }

    @Test
    public void largeCurrentTimeNearLongMaxValueDoesNotThrow() {
        // Choose a small increment to make overflow easy to trigger.
        Duration smallInc = Duration.buildByMilliseconds(10);
        SimpleInvocationGate gate = new SimpleInvocationGate(smallInc);

        long nearMax = Long.MAX_VALUE - 5; // 5 ms before overflow
        // First call – should succeed (not too soon) and must not throw.
        assertFalse(gate.isTooSoon(nearMax));

        // Second call – same timestamp, should be “too soon”.
        assertTrue(gate.isTooSoon(nearMax));

        // A call that forces overflow of next2 (nearMax + 10 wraps around).
        // The method must still behave deterministically and not throw.
        assertFalse(gate.isTooSoon(Long.MAX_VALUE));
    }

    @Test
    public void concurrentCallsOnlyOneReturnsFalsePerInterval() throws Exception {
        final Duration interval = Duration.buildByMilliseconds(50);
        final SimpleInvocationGate gate = new SimpleInvocationGate(interval);
        final int threadCount = 20;
        final ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final AtomicInteger falseCount = new AtomicInteger(0);
        final long now = System.currentTimeMillis();

        for (int i = 0; i < threadCount; i++) {
            exec.submit(() -> {
                try {
                    startLatch.await(); // synchronize start
                    if (!gate.isTooSoon(now)) {
                        falseCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();   // release all threads
        doneLatch.await();        // wait for completion
        exec.shutdownNow();

        // Exactly one thread should see “not too soon” (false), all others true.
        assertEquals(1, falseCount.get());
    }

    /*** 3. VALIDATION OF CONSTRUCTORS ***/

    @Test
    public void constructorWithCustomDurationStoresIncrementCorrectly() {
        Duration fiveMinutes = Duration.buildByMinutes(5);
        SimpleInvocationGate gate = new SimpleInvocationGate(fiveMinutes);
        // No direct accessor for `increment`, but we can infer its effect.
        long fiveMinMillis = fiveMinutes.getMilliseconds();

        assertFalse(gate.isTooSoon(0L));                // first call allowed
        assertTrue(gate.isTooSoon(0L));                 // immediate second call blocked
        assertFalse(gate.isTooSoon(fiveMinMillis));    // after 5 min allowed again
    }

    @Test
    public void defaultConstructorDelegatesToDefaultIncrement() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // The default increment constant is public; reuse it for verification.
        long defaultInc = SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds();

        assertFalse(gate.isTooSoon(0L));
        assertTrue(gate.isTooSoon(0L));
        assertFalse(gate.isTooSoon(defaultInc));
    }
}
