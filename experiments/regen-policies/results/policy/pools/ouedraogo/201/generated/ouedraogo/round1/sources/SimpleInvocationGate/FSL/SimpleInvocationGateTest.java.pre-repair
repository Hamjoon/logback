package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class SimpleInvocationGateTest {

    @Test
    public void testIsTooSoonWithNegativeOneReturnsFalse() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse("isTooSoon(-1) must return false", gate.isTooSoon(-1L));
    }

    @Test
    public void testFirstCallReturnsFalseAndAdvancesNext() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        long now = 1_000L; // arbitrary current time

        // first call: should be allowed (returns false)
        assertFalse("First call should not be too soon", gate.isTooSoon(now));

        // after the first call, the internal next value is now + increment (60 s)
        long increment = SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds();
        long expectedNext = now + increment;

        // a call with a time still before the calculated next must be rejected
        assertTrue("Subsequent call before next should be too soon",
                gate.isTooSoon(now + increment - 1));
    }

    @Test
    public void testSubsequentCallAfterIncrementReturnsTrue() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        long now = 5_000L;

        // first call moves the gate forward
        assertFalse(gate.isTooSoon(now));

        // second call with the same timestamp should be rejected because next has moved forward
        assertTrue("Second call with same timestamp should be too soon", gate.isTooSoon(now));
    }

    @Test
    public void testCustomIncrementBehaviour() {
        // Use a short increment (2 seconds) to make the test easier to reason about
        Duration twoSeconds = Duration.buildBySeconds(2);
        SimpleInvocationGate gate = new SimpleInvocationGate(twoSeconds);

        long base = 10_000L;

        // first invocation allowed
        assertFalse(gate.isTooSoon(base));

        // any call before base + 2000 ms must be rejected
        assertTrue(gate.isTooSoon(base + 1_999L));

        // exactly at the boundary is allowed again
        assertFalse(gate.isTooSoon(base + 2_000L));
    }

    @Test
    public void testZeroIncrementNeverBlocks() {
        Duration zero = Duration.buildByMilliseconds(0);
        SimpleInvocationGate gate = new SimpleInvocationGate(zero);

        long t = 12345L;

        // With a zero increment the gate never advances; each call should be allowed (false)
        assertFalse(gate.isTooSoon(t));
        assertFalse(gate.isTooSoon(t));
        assertFalse(gate.isTooSoon(t + 1));
        assertFalse(gate.isTooSoon(-1L)); // -1 is always false
    }

    @Test
    public void testConcurrentCallsOneSucceedsOtherFails() throws Exception {
        final Duration inc = Duration.buildByMilliseconds(10);
        final SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        final long currentTime = 50L;

        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch start = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(2);
        final boolean[] results = new boolean[2];

        Runnable task = new Runnable() {
            @Override
            public void run() {
                ready.countDown();          // signal ready
                try {
                    start.await();          // wait for the go signal
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // store the result (true == too soon, false == allowed)
                results[(int) Thread.currentThread().getId() % 2] = gate.isTooSoon(currentTime);
                done.countDown();           // signal completion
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
        // Wait for both to finish
        done.await();

        // Exactly one thread should have succeeded in setting the next value (returns false)
        // and the other should see the gate as too soon (returns true).
        int falseCount = 0;
        int trueCount = 0;
        for (boolean r : results) {
            if (r) {
                trueCount++;
            } else {
                falseCount++;
            }
        }
        assertEquals("One thread must see gate as not too soon", 1, falseCount);
        assertEquals("The other thread must see gate as too soon", 1, trueCount);
    }
}
