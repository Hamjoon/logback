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
 */
public class BasicSequenceNumberGeneratorTest {

    @Test
    public void testInitialSequenceNumber() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        long first = generator.nextSequenceNumber();
        assertEquals("The first sequence number should be 1", 1L, first);
    }

    @Test
    public void testIncrementSequenceNumber() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        long first = generator.nextSequenceNumber(); // 1
        long second = generator.nextSequenceNumber(); // 2
        long third = generator.nextSequenceNumber(); // 3

        assertEquals(1L, first);
        assertEquals(2L, second);
        assertEquals(3L, third);
    }

    @Test
    public void testMultipleInstancesIndependent() {
        BasicSequenceNumberGenerator genA = new BasicSequenceNumberGenerator();
        BasicSequenceNumberGenerator genB = new BasicSequenceNumberGenerator();

        // Both should start at 1 independently
        assertEquals(1L, genA.nextSequenceNumber());
        assertEquals(1L, genB.nextSequenceNumber());

        // Advance each a different number of times
        assertEquals(2L, genA.nextSequenceNumber()); // genA now at 2
        assertEquals(2L, genB.nextSequenceNumber()); // genB now at 2
        assertEquals(3L, genA.nextSequenceNumber()); // genA now at 3
    }

    @Test
    public void testConcurrentAccess() throws Exception {
        final int threadCount = 100;
        final BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        final Set<Long> results = new HashSet<>();
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // ensure all threads start together
                    long seq = generator.nextSequenceNumber();
                    synchronized (results) {
                        results.add(seq);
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

        // Wait for all threads to finish
        assertTrue("Threads did not finish in time",
                doneLatch.await(5, TimeUnit.SECONDS));

        executor.shutdownNow();

        // Verify we received exactly 'threadCount' distinct sequence numbers
        assertEquals("All sequence numbers should be unique", threadCount, results.size());

        // The highest sequence number should equal threadCount (since we started from 1)
        long max = results.stream().mapToLong(Long::longValue).max().orElse(0L);
        assertEquals("Maximum sequence number should equal thread count", threadCount, max);
    }
}
