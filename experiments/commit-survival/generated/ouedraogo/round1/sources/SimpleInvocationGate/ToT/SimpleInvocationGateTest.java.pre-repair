package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleInvocationGate}.
 *
 * The tests cover:
 * <ul>
 *   <li>Special sentinel value {@code -1}</li>
 *   <li>Behaviour with the default increment (60 s)</li>
 *   <li>Behaviour with a custom increment</li>
 *   <li>Repeated calls before the next window expires</li>
 *   <li>Concurrent invocations – only one thread may pass per window</li>
 * </ul>
 */
public class SimpleInvocationGateTest {

    /**
     * When {@code currentTime == -1} the gate must **never** consider the call
     * “too soon”.  The method should always return {@code false} regardless of
     * internal state.
     */
    @Test
    public void shouldReturnFalseWhenCurrentTimeIsMinusOne() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse(gate.isTooSoon(-1L));

        // call again with -1 after the gate has been advanced – still false
        gate.isTooSoon(1000L); // advance the gate once
        assertFalse(gate.isTooSoon(-1L));
    }

    /**
     * Verify the default increment (60 seconds) is applied correctly.
     * The first call with a time >= current {@code next} should return {@code false}
     * and set {@code next} to {@code currentTime + 60 000 ms}.
     * Subsequent calls within the 60‑second window must return {@code true}.
     */
    @Test
    public void defaultIncrementBehaviour() throws Exception {
        SimpleInvocationGate gate = new SimpleInvocationGate();

        long t0 = 1_000L; // 1 second
        // first call – gate is not “too soon”
        assertFalse(gate.isTooSoon(t0));

        // The internal next should now be t0 + 60 000 ms
        long expectedNext = t0 + SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds();
        long actualNext = (Long) gate.getClass()
                .getDeclaredField("atomicNext")
                .get(gate)
                .getClass()
                .getMethod("get")
                .invoke(gate.getClass().getDeclaredField("atomicNext").get(gate));
        assertEquals(expectedNext, actualNext);

        // call again with a time still inside the window – should be “too soon”
        assertTrue(gate.isTooSoon(t0 + 30_000L)); // 30 s later

        // call after the window has elapsed – should be allowed again
        assertFalse(gate.isTooSoon(expectedNext));
    }

    /**
     * Same as {@link #defaultIncrementBehaviour()} but using a custom
     * increment of 5 seconds.  This proves that the constructor correctly
     * stores the supplied {@link Duration}.
     */
    @Test
    public void customIncrementBehaviour() throws Exception {
        Duration fiveSeconds = Duration.buildBySeconds(5);
        SimpleInvocationGate gate = new SimpleInvocationGate(fiveSeconds);

        long t0 = 10_000L; // 10 s
        assertFalse(gate.isTooSoon(t0));

        long expectedNext = t0 + fiveSeconds.getMilliseconds(); // 15 s total
        // read atomicNext via reflection
        java.lang.reflect.Field f = SimpleInvocationGate.class.getDeclaredField("atomicNext");
        f.setAccessible(true);
        AtomicLong atomicNext = (AtomicLong) f.get(gate);
        assertEquals(expectedNext, atomicNext.get());

        // still inside the 5‑second window
        assertTrue(gate.isTooSoon(t0 + 2_000L));

        // after the window
        assertFalse(gate.isTooSoon(expectedNext));
    }

    /**
     * After a successful passage, any subsequent call with a timestamp
     * that is still lower than the stored {@code next} must return {@code true}.
     */
    @Test
    public void subsequentCallsBeforeNextAreTooSoon() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildBySeconds(2));

        long base = 5_000L;
        assertFalse(gate.isTooSoon(base)); // first allowed call
        // next is now base + 2000 = 7000
        assertTrue(gate.isTooSoon(base + 1_000L)); // 1 s later -> too soon
        assertTrue(gate.isTooSoon(base + 1_999L)); // just before the window expires
    }

    /**
     * Simulate two threads racing to call {@code isTooSoon} with the same
     * timestamp.  Exactly one thread must obtain {@code false} (i.e. pass
     * through the gate) while the other receives {@code true}.
     *
     * The test uses a {@link CountDownLatch} to start both threads at the
     * same moment and records the results in thread‑safe containers.
     */
    @Test
    public void concurrentInvocationsOnlyOnePassesPerWindow() throws Exception {
        final SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildByMilliseconds(100)); // short window
        final long sharedTime = System.currentTimeMillis();

        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch start = new CountDownLatch(1);
        final AtomicInteger falseCount = new AtomicInteger(0);
        final AtomicInteger trueCount = new AtomicInteger(0);
        final AtomicBoolean exceptionOccurred = new AtomicBoolean(false);

        Runnable task = () -> {
            ready.countDown(); // signal ready
            try {
                start.await(); // wait for the go‑signal
                boolean result = gate.isTooSoon(sharedTime);
                if (result) {
                    trueCount.incrementAndGet();
                } else {
                    falseCount.incrementAndGet();
                }
            } catch (Exception e) {
                exceptionOccurred.set(true);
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

        t1.join();
        t2.join();

        assertFalse("No unexpected exception should be thrown", exceptionOccurred.get());

        // Exactly one thread must have received false (allowed) and the other true (blocked)
        assertEquals("Exactly one thread should be allowed", 1, falseCount.get());
        assertEquals("Exactly one thread should be blocked", 1, trueCount.get());
    }
}
