package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleInvocationGate}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour when the supplied time is {@code -1} (TIME_UNAVAILABLE).</li>
 *   <li>Normal gate opening and closing with the default increment (60 seconds).</li>
 *   <li>Gate operation with a custom {@link Duration} increment.</li>
 *   <li>Correct handling of concurrent invocations – only one thread may pass
 *       the gate for a given time slice.</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are created through the public
 * constructors/factory methods supplied in the source code.
 */
public class SimpleInvocationGateTest {

    /**
     * The gate should never consider the special value {@code -1}
     * as “too soon”.  According to the implementation it must return
     * {@code false} and must not change the internal state.
     */
    @Test
    public void testIsTooSoonWhenTimeUnavailable() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse("TIME_UNAVAILABLE (-1) must never be considered too soon",
                gate.isTooSoon(-1L));

        // a second call with a normal timestamp must still behave normally
        long now = System.currentTimeMillis();
        assertFalse("First regular call after -1 must be allowed",
                gate.isTooSoon(now));
    }

    /**
     * Verify the normal lifecycle with the default increment (60 seconds):
     * <ol>
     *   <li>First call with a timestamp greater than or equal to the internal
     *       {@code next} value must succeed (return {@code false}).</li>
     *   <li>Subsequent calls before the next window expires must return {@code true}.</li>
     *   <li>When the timestamp reaches or exceeds the stored {@code next},
     *       the gate opens again.</li>
     * </ol>
     */
    @Test
    public void testIsTooSoonDefaultIncrementLifecycle() {
        SimpleInvocationGate gate = new SimpleInvocationGate(); // default 60 s

        long base = 1_000L;                         // arbitrary start time
        long increment = SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds(); // 60 000 ms

        // 1️⃣ first call – gate is open
        assertFalse("First call should not be 'too soon'", gate.isTooSoon(base));

        // 2️⃣ call inside the window – should be blocked
        long insideWindow = base + (increment / 2); // 30 seconds later
        assertTrue("Call within the increment window must be 'too soon'",
                gate.isTooSoon(insideWindow));

        // 3️⃣ call exactly at the boundary – gate opens again
        long atBoundary = base + increment;
        assertFalse("Call at the boundary must not be 'too soon'",
                gate.isTooSoon(atBoundary));

        // 4️⃣ another call shortly after boundary – blocked again
        assertTrue("Subsequent call after boundary must be 'too soon'",
                gate.isTooSoon(atBoundary + 1));
    }

    /**
     * The gate must respect a custom {@link Duration} supplied at construction.
     * This test uses a 5‑second increment and checks that the internal “next”
     * point is calculated as {@code currentTime + increment}.
     */
    @Test
    public void testIsTooSoonWithCustomIncrement() {
        Duration fiveSeconds = Duration.buildBySeconds(5); // 5 s = 5 000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(fiveSeconds);

        long now = 10_000L;
        long expectedNext = now + fiveSeconds.getMilliseconds();

        // first invocation – should open the gate
        assertFalse(gate.isTooSoon(now));

        // any call before the expected next point must be blocked
        assertTrue(gate.isTooSoon(now + 4_999L));

        // exactly at the calculated next point must open the gate again
        assertFalse(gate.isTooSoon(expectedNext));
    }

    /**
     * Simulate two threads calling {@code isTooSoon} at the same logical
     * time.  Because the method uses {@code compareAndSet}, only one thread
     * can succeed in updating the internal counter; the other must see the
     * gate as “too soon”.
     *
     * The test uses a {@link CountDownLatch} to start both threads
     * simultaneously and records the results in thread‑safe containers.
     */
    @Test
    public void testConcurrentInvocationsOnlyOnePasses() throws Exception {
        final SimpleInvocationGate gate = new SimpleInvocationGate(); // default increment
        final long sharedTime = System.currentTimeMillis();

        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch start = new CountDownLatch(1);
        final AtomicInteger falseCount = new AtomicInteger(0);
        final AtomicInteger trueCount  = new AtomicInteger(0);
        final AtomicBoolean exceptionOccurred = new AtomicBoolean(false);

        Runnable task = () -> {
            ready.countDown();          // signal that this thread is ready
            try {
                start.await();          // wait for the go‑signal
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

        // Join both threads to ensure completion
        t1.join();
        t2.join();

        assertFalse("No thread should have thrown an exception", exceptionOccurred.get());

        // Exactly one thread must have seen the gate as open (false),
        // the other must have been blocked (true).
        assertThat("Exactly one thread should receive false (gate open)",
                falseCount.get(), is(1));
        assertThat("Exactly one thread should receive true (gate closed)",
                trueCount.get(), is(1));
    }
}
