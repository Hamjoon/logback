package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Unit tests for {@link BasicSequenceNumberGenerator}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic sequential behaviour of {@code nextSequenceNumber()}</li>
 *   <li>Independence of multiple generator instances</li>
 *   <li>Thread‑safety under concurrent access</li>
 *   <li>Implementation of the {@link SequenceNumberGenerator} and {@link ContextAware} contracts</li>
 * </ul>
 */
public class BasicSequenceNumberGeneratorTest {

    /**
     * The first call to {@code nextSequenceNumber()} must return {@code 1}
     * because the underlying {@link java.util.concurrent.atomic.AtomicLong}
     * starts at {@code 0} and is incremented before returning.
     */
    @Test
    public void testFirstSequenceNumberIsOne() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        long first = gen.nextSequenceNumber();
        assertEquals("The first sequence number should be 1", 1L, first);
    }

    /**
     * Subsequent calls must increase monotonically by exactly one.
     */
    @Test
    public void testMonotonicIncrement() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        long previous = 0L;
        for (int i = 1; i <= 10; i++) {
            long current = gen.nextSequenceNumber();
            assertEquals("Sequence should start at 1 and increase by 1 each call", i, current);
            assertTrue("Sequence must be greater than previous value", current > previous);
            previous = current;
        }
    }

    /**
     * Two distinct generator instances must maintain independent counters.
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

        // Continue with genA and genB to ensure they stay independent
        assertEquals(4L, genA.nextSequenceNumber());
        assertEquals(2L, genB.nextSequenceNumber());
    }

    /**
     * Verify that the class implements {@link SequenceNumberGenerator}
     * and, by inheritance, {@link ContextAware}.
     */
    @Test
    public void testInterfaceImplementation() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        assertTrue("Generator must implement SequenceNumberGenerator",
                gen instanceof SequenceNumberGenerator);
        assertTrue("Generator must also be a ContextAware",
                gen instanceof ContextAware);
    }

    /**
     * Concurrency test: 10 threads each request 1 000 sequence numbers.
     * The resulting set must contain exactly the numbers 1 … 10 000
     * with no duplicates or gaps, proving that {@code nextSequenceNumber()}
     * is thread‑safe.
     */
    @Test
    public void testThreadSafetyUnderConcurrentAccess() throws InterruptedException {
        final int threadCount = 10;
        final int perThreadCalls = 1_000;
        final int totalCalls = threadCount * perThreadCalls;

        final BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        final ConcurrentLinkedQueue<Long> results = new ConcurrentLinkedQueue<>();
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                try {
                    startLatch.await(); // ensure all threads start together
                    for (int j = 0; j < perThreadCalls; j++) {
                        results.add(generator.nextSequenceNumber());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all worker threads
        startLatch.countDown();
        // Wait for all to finish
        doneLatch.await();

        // Verify we have exactly the expected amount of results
        assertEquals("All sequence numbers must be produced", totalCalls, results.size());

        // Verify the range and uniqueness
        Set<Long> unique = new HashSet<>(results);
        assertEquals("All generated numbers must be unique", totalCalls, unique.size());

        for (long expected = 1L; expected <= totalCalls; expected++) {
            assertTrue("Missing sequence number: " + expected, unique.contains(expected));
        }
    }
}
