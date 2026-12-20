package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Comprehensive unit tests for {@link BasicSequenceNumberGenerator}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Correct initial value and monotonic increase of sequence numbers.</li>
 *   <li>Independence of multiple generator instances.</li>
 *   <li>Thread‑safety under concurrent access – no duplicates and a total count equal to the number of invocations.</li>
 *   <li>Verification that the class implements the expected interfaces.</li>
 * </ul>
 */
public class BasicSequenceNumberGeneratorTest {

    /**
     * Verify that the generator implements {@link SequenceNumberGenerator}
     * and, through inheritance, {@link ContextAware}.
     */
    @Test
    public void testImplementsInterfaces() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        assertTrue("Should implement SequenceNumberGenerator", generator instanceof SequenceNumberGenerator);
        assertTrue("Should implement ContextAware via ContextAwareBase", generator instanceof ContextAware);
    }

    /**
     * The first call to {@code nextSequenceNumber()} must return {@code 1}
     * because the underlying {@link java.util.concurrent.atomic.AtomicLong}
     * is initialised to {@code 0} and then incremented.
     */
    @Test
    public void testInitialSequenceNumber() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        long first = generator.nextSequenceNumber();
        assertEquals("First sequence number should be 1", 1L, first);
    }

    /**
     * Subsequent calls must increase monotonically by exactly one.
     */
    @Test
    public void testSequentialCalls() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        long previous = generator.nextSequenceNumber(); // 1
        for (int i = 0; i < 10; i++) {
            long current = generator.nextSequenceNumber();
            assertEquals("Sequence number should increase by 1", previous + 1, current);
            previous = current;
        }
    }

    /**
     * Two separate instances must maintain independent counters.
     */
    @Test
    public void testMultipleInstancesIndependence() {
        BasicSequenceNumberGenerator genA = new BasicSequenceNumberGenerator();
        BasicSequenceNumberGenerator genB = new BasicSequenceNumberGenerator();

        // Advance genA three times
        assertEquals(1L, genA.nextSequenceNumber());
        assertEquals(2L, genA.nextSequenceNumber());
        assertEquals(3L, genA.nextSequenceNumber());

        // genB should still start at 1
        assertEquals(1L, genB.nextSequenceNumber());

        // Continue with genA and verify it does not affect genB
        assertEquals(4L, genA.nextSequenceNumber());
        assertEquals(2L, genB.nextSequenceNumber());
    }

    /**
     * Stress test the generator under concurrent access.
     *
     * <p>The test creates a fixed pool of threads. Each thread calls
     * {@code nextSequenceNumber()} a known number of times. After all
     * threads finish, we verify:
     * <ul>
     *   <li>No duplicate values were produced.</li>
     *   <li>The highest value equals the total number of invocations.</li>
     *   <li>The set size equals the total number of invocations.</li>
     * </ul>
     */
    @Test
    public void testConcurrentAccessNoDuplicates() throws Exception {
        final int threadCount = 20;
        final int callsPerThread = 500;
        final int totalCalls = threadCount * callsPerThread;

        final BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        final Set<Long> seen = new ConcurrentSkipListSet<>();
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.execute(() -> {
                try {
                    startLatch.await(); // ensure all threads start together
                    for (int j = 0; j < callsPerThread; j++) {
                        long seq = generator.nextSequenceNumber();
                        // The set will reject duplicates; we just add.
                        seen.add(seq);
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

        // Wait for completion (with a timeout to avoid hanging tests)
        assertTrue("All threads should finish within timeout",
                doneLatch.await(10, TimeUnit.SECONDS));

        executor.shutdownNow();

        assertEquals("Number of unique sequence numbers should equal total calls",
                totalCalls, seen.size());

        // The maximum value should be exactly totalCalls (since we start at 1)
        assertEquals("Highest sequence number should equal total calls",
                totalCalls, seen.stream().mapToLong(Long::longValue).max().orElse(0L));
    }
}
