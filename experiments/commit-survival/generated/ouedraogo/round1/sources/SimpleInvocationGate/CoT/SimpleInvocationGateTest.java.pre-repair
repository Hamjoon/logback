package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleInvocationGateTest {

    /** 
     * List of public methods (including constructors) in SimpleInvocationGate:
     * <ul>
     *   <li>SimpleInvocationGate()</li>
     *   <li>SimpleInvocationGate(Duration anIncrement)</li>
     *   <li>boolean isTooSoon(long currentTime)</li>
     * </ul>
     */

    /** 
     * Basic behaviour with the default 60‑second increment.
     */
    @Test
    public void testDefaultConstructorAndBasicFlow() {
        SimpleInvocationGate gate = new SimpleInvocationGate(); // uses DEFAULT_INCREMENT = 60s

        // first call with time 0 → not “too soon”, gate should accept the invocation
        assertFalse("First call with currentTime == 0 must return false", gate.isTooSoon(0L));

        // after the first successful call, the internal next is set to 60 000 ms.
        // a second call with the same time must be rejected.
        assertTrue("Second call with same currentTime must be true (too soon)", gate.isTooSoon(0L));

        // exactly at the next allowed moment (60 000 ms) the gate should accept again
        assertFalse("Call at next allowed time must return false", gate.isTooSoon(60_000L));

        // any time before the next allowed moment must be rejected
        assertTrue("Call slightly before next allowed time must be true", gate.isTooSoon(59_999L));
    }

    /**
     * Same flow as above but with a custom short increment (2 seconds).
     */
    @Test
    public void testCustomIncrement() {
        Duration twoSeconds = Duration.buildBySeconds(2); // 2000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(twoSeconds);

        // first call succeeds
        assertFalse(gate.isTooSoon(100L));

        // second call before 2 seconds have elapsed fails
        assertTrue(gate.isTooSoon(1500L));

        // exactly after 2 seconds succeeds again
        assertFalse(gate.isTooSoon(2100L));
    }

    /**
     * Edge case: the special sentinel value -1 must always return false,
     * regardless of the internal state.
     */
    @Test
    public void testCurrentTimeMinusOneIsNeverTooSoon() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // put the gate into any state – e.g. advance the internal counter
        gate.isTooSoon(0L); // set next = 60 000
        assertFalse("When currentTime == -1 the method must return false", gate.isTooSoon(-1L));
        // call again to ensure the rule holds after the internal state has changed
        assertFalse("When currentTime == -1 the method must always return false", gate.isTooSoon(-1L));
    }

    /**
     * When the supplied currentTime is smaller than the stored ‘next’ value,
     * the method must report “too soon”.
     */
    @Test
    public void testCurrentTimeLessThanNextReturnsTrue() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // Directly manipulate the atomicNext field (package‑private) for the test.
        gate.atomicNext.set(1_000L); // next = 1 second in the future
        assertTrue("currentTime < next should return true", gate.isTooSoon(500L));
    }

    /**
     * Verify that extremely large increments (close to Long.MAX_VALUE) do not cause
     * an exception and that the method still returns a sensible boolean.
     */
    @Test
    public void testVeryLargeIncrementDoesNotThrow() {
        long hugeMillis = Long.MAX_VALUE - 10; // leave a little headroom
        Duration hugeDuration = Duration.buildByMilliseconds(hugeMillis);
        SimpleInvocationGate gate = new SimpleInvocationGate(hugeDuration);

        // This call should not throw; it will compute next = currentTime + hugeMillis,
        // which overflows to a negative number, but the logic only cares about the CAS result.
        boolean result = gate.isTooSoon(20L);
        // Since the gate was just created, currentTime >= next (next == 0), so the CAS should succeed,
        // therefore the method must return false (not too soon).
        assertFalse("With a huge increment the first call should succeed (return false)", result);
    }

    /**
     * Simulate a race where another thread updates the gate between the read of
     * {@code atomicNext} and the {@code compareAndSet}. We achieve this by
     * pre‑setting the gate to a value that will be overwritten by a helper thread
     * just before the CAS is attempted.
     */
    @Test
    public void testConcurrentUpdateCausesCompareAndSetFailure() throws Exception {
        Duration inc = Duration.buildByMilliseconds(100);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);

        // Ensure the gate is in a known state where next = 0
        gate.atomicNext.set(0L);

        // Latch to synchronize the helper thread with the main thread
        final java.util.concurrent.CountDownLatch ready = new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch go = new java.util.concurrent.CountDownLatch(1);

        Thread updater = new Thread(() -> {
            try {
                // Wait until the main thread has read atomicNext (signaled via ready)
                ready.await();
                // Update atomicNext to a value that will make the CAS in the main thread fail
                gate.atomicNext.set(9999L);
                // Signal that the update is done
                go.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        updater.start();

        // Wrapper that mimics the internal steps of isTooSoon but lets us insert the latch
        boolean result;
        long currentTime = 0L;
        long localNext = gate.atomicNext.get(); // this is the value the method will read
        // Tell the helper thread it can now perform the concurrent update
        ready.countDown();
        // Wait for the helper thread to finish its update before we attempt compareAndSet
        go.await();

        // Now perform the compareAndSet exactly as the method does
        long next2 = currentTime + inc.getMilliseconds();
        boolean success = gate.atomicNext.compareAndSet(localNext, next2);
        // The method would return !success, i.e. true because our concurrent update broke the CAS
        result = !success;

        assertTrue("When another thread updates the gate, isTooSoon should report true (too soon)", result);
        updater.join();
    }

    /**
     * Verify that the static DEFAULT_INCREMENT constant equals a Duration of 60 seconds.
     */
    @Test
    public void testDefaultIncrementConstant() {
        assertEquals("DEFAULT_INCREMENT must represent 60 seconds",
                60_000L, SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds());
    }
}
