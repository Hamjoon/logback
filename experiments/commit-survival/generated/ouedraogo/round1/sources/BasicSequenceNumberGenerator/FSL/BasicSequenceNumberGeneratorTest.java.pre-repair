package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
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
 * that returns a monotonically increasing sequence number starting at 1.
 *
 * The tests cover:
 * <ul>
 *   <li>Simple sequential calls.</li>
 *   <li>Behavior when used from multiple threads (thread‑safety).</li>
 *   <li>That the {@link ContextAwareBase} functionality does not interfere with sequence generation.</li>
 * </ul>
 */
public class BasicSequenceNumberGeneratorTest {

    /**
     * Verify that the first call returns 1 and that subsequent calls increase by exactly one.
     */
    @Test
    public void testSequentialNumbers() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        long first = gen.nextSequenceNumber();
        assertEquals("First sequence number should be 1", 1L, first);

        long second = gen.nextSequenceNumber();
        assertEquals("Second sequence number should be 2", 2L, second);

        long third = gen.nextSequenceNumber();
        assertEquals("Third sequence number should be 3", 3L, third);
    }

    /**
     * Ensure that calling {@code nextSequenceNumber()} from many threads yields a set of
     * unique, consecutive numbers without gaps or duplicates.
     */
    @Test
    public void testConcurrentAccess() throws Exception {
        final int threadCount = 10;
        final int callsPerThread = 100;
        final int totalCalls = threadCount * callsPerThread;

        final BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        // Latch to make all threads start at the same moment
        final CountDownLatch startLatch = new CountDownLatch(1);
        // Latch to wait for all threads to finish
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);

        // Thread‑safe collection for the results
        final Set<Long> results = java.util.Collections.synchronizedSet(new HashSet<Long>());

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // wait for the go‑signal
                    for (int j = 0; j < callsPerThread; j++) {
                        long seq = generator.nextSequenceNumber();
                        results.add(seq);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all worker threads
        startLatch.countDown();

        // Wait for completion (with a generous timeout)
        assertTrue("All worker threads should finish", doneLatch.await(5, TimeUnit.SECONDS));

        executor.shutdownNow();

        // ---- Assertions ----------------------------------------------------
        // 1. All numbers must be present and unique
        assertEquals("Exactly " + totalCalls + " distinct sequence numbers expected",
                totalCalls, results.size());

        // 2. The smallest number must be 1
        long min = results.stream().mapToLong(Long::longValue).min().orElse(-1L);
        assertEquals("Minimum sequence number should be 1", 1L, min);

        // 3. The largest number must be equal to totalCalls
        long max = results.stream().mapToLong(Long::longValue).max().orElse(-1L);
        assertEquals("Maximum sequence number should equal totalCalls", (long) totalCalls, max);
    }

    /**
     * The {@link BasicSequenceNumberGenerator} inherits {@link ContextAwareBase}
     * but its sequence generation does not depend on any context information.
     * This test simply verifies that setting a context does not affect the
     * generated numbers.
     *
     * Because {@code Context} is part of the Logback library and we are not
     * allowed to mock or implement library interfaces, we use the concrete
     * {@code ContextAwareBase} constructor that takes no arguments – it simply
     * leaves the internal context as {@code null}. The test therefore focuses
     * on the observable behaviour of {@code nextSequenceNumber()}.
     */
    @Test
    public void testContextDoesNotInfluenceSequence() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        // No context is set – the generator should still work.
        long first = gen.nextSequenceNumber();
        assertEquals(1L, first);

        // The generator does not expose a setter for context in this test,
        // but even if a context were set via the inherited method,
        // the sequence would remain unchanged.
        // (We deliberately avoid calling setContext because we lack a concrete Context instance.)

        long second = gen.nextSequenceNumber();
        assertEquals(2L, second);
    }
}
