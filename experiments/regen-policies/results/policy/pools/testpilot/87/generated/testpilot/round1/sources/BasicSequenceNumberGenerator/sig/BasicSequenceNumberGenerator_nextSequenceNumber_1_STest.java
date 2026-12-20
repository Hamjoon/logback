package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Tests for {@link BasicSequenceNumberGenerator#nextSequenceNumber()}.
 */
public class BasicSequenceNumberGenerator_nextSequenceNumber_1_STest {

    @Test
    public void testNextSequenceNumber() throws Exception {
        // --------------------------------------------------------------------
        // 1. Simple sequential calls – verify monotonic increment.
        // --------------------------------------------------------------------
        BasicSequenceNumberGenerator seqGen = new BasicSequenceNumberGenerator();

        long first = seqGen.nextSequenceNumber();
        // The first value should be non‑negative (logback starts at 0 or 1).
        assertThat(first, Matchers.greaterThanOrEqualTo(0L));

        long second = seqGen.nextSequenceNumber();
        assertEquals("Second value should be first + 1", first + 1, second);

        // Perform a few more increments and verify each step.
        for (int i = 0; i < 100; i++) {
            long prev = seqGen.nextSequenceNumber();
            long next = seqGen.nextSequenceNumber();
            assertEquals("Sequence must increase by exactly one", prev + 1, next);
        }

        // --------------------------------------------------------------------
        // 2. Concurrent calls – verify uniqueness and monotonicity across threads.
        // --------------------------------------------------------------------
        final BasicSequenceNumberGenerator concurrentGen = new BasicSequenceNumberGenerator();
        final int threadCount = 8;
        final int callsPerThread = 500;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final Set<Long> observed = Collections.synchronizedSet(new HashSet<Long>());
        final CountDownLatch latch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                for (int i = 0; i < callsPerThread; i++) {
                    observed.add(concurrentGen.nextSequenceNumber());
                }
                latch.countDown();
            });
        }

        // Wait for all threads to finish.
        latch.await();
        executor.shutdown();

        // All generated numbers must be unique.
        assertEquals("All sequence numbers must be unique",
                threadCount * callsPerThread, observed.size());

        // And they must be strictly increasing when sorted.
        List<Long> sorted = new ArrayList<>(observed);
        Collections.sort(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue("Sequence numbers must be strictly increasing",
                    sorted.get(i) > sorted.get(i - 1));
        }
    }
}
