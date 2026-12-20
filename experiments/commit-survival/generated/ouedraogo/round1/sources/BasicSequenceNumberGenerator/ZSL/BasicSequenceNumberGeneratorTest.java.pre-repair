package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Unit tests for {@link BasicSequenceNumberGenerator}.
 *
 * The class under test is a very small wrapper around {@link java.util.concurrent.atomic.AtomicLong}
 * that implements {@link SequenceNumberGenerator}.  The tests therefore concentrate on the
 * {@code nextSequenceNumber()} contract, covering:
 *
 * <ul>
 *   <li>Initial value (should be {@code 1})</li>
 *   <li>Monotonic increase on successive calls</li>
 *   <li>Independence of multiple instances</li>
 *   <li>Thread‑safety under concurrent access</li>
 * </ul>
 *
 * No mocking framework is used – only real objects from the public API are created,
 * respecting the restriction not to mock or subclass library abstractions.
 */
public class BasicSequenceNumberGeneratorTest {

    /**
     * The first call to {@code nextSequenceNumber()} must return {@code 1}
     * because the underlying {@link java.util.concurrent.atomic.AtomicLong}
     * is initialised to {@code 0}.
     */
    @Test
    public void testFirstSequenceNumberIsOne() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        long first = generator.nextSequenceNumber();
        assertEquals("The first sequence number should be 1", 1L, first);
    }

    /**
     * Subsequent calls must increase monotonically by exactly one.
     */
    @Test
    public void testMonotonicIncrease() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        long previous = generator.nextSequenceNumber(); // 1
        for (int i = 2; i <= 10; i++) {
            long current = generator.nextSequenceNumber();
            assertEquals("Sequence number should increase by 1 each call", previous + 1, current);
            previous = current;
        }
    }

    /**
     * Two independent generator instances must maintain independent counters.
     */
    @Test
    public void testIndependentInstances() {
        BasicSequenceNumberGenerator genA = new BasicSequenceNumberGenerator();
        BasicSequenceNumberGenerator genB = new BasicSequenceNumberGenerator();

        // Advance genA three times
        assertEquals(1L, genA.nextSequenceNumber());
        assertEquals(2L, genA.nextSequenceNumber());
        assertEquals(3L, genA.nextSequenceNumber());

        // genB should still start at 1
        assertEquals(1L, genB.nextSequenceNumber());
        assertEquals(2L, genB.nextSequenceNumber());
    }

    /**
     * Verify that the generator behaves correctly when accessed from many threads
     * simultaneously.  The test launches a pool of threads, each asking the
     * generator for a number of sequence values.  All returned values must be
     * unique and form a contiguous range from 1 to totalCalls.
     */
    @Test
    public void testConcurrentAccess() throws Exception {
        final BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        final int threadCount = 20;
        final int callsPerThread = 1000;
        final int totalCalls = threadCount * callsPerThread;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final Set<Long> results = java.util.Collections.synchronizedSet(new HashSet<Long>());

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // make sure all threads start together
                    for (int j = 0; j < callsPerThread; j++) {
                        long value = generator.nextSequenceNumber();
                        results.add(value);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads
        startLatch.countDown();

        // Wait for completion
        boolean finished = doneLatch.await(10, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertTrue("All threads should finish within the timeout", finished);
        assertEquals("All generated numbers must be unique", totalCalls, results.size());

        // Verify that we have a contiguous range starting at 1
        for (long expected = 1L; expected <= totalCalls; expected++) {
            assertTrue("Missing sequence number: " + expected, results.contains(expected));
        }
    }
}
