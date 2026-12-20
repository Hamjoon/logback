package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BasicSequenceNumberGenerator_nextSequenceNumber_1_SBTest {

    @Test
    public void testNextSequenceNumber() throws Exception {
        // Simple sequential checks
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        long first = generator.nextSequenceNumber();
        assertEquals("First call should return 1", 1L, first);

        long second = generator.nextSequenceNumber();
        assertEquals("Second call should return 2", 2L, second);

        // Concurrency test: many threads calling nextSequenceNumber()
        final int threadCount = 10;
        final int callsPerThread = 100;
        final java.util.Set<Long> results = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
        java.util.List<Thread> threads = new java.util.ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < callsPerThread; j++) {
                    results.add(generator.nextSequenceNumber());
                }
            });
            threads.add(t);
            t.start();
        }

        // Wait for all threads to finish
        for (Thread t : threads) {
            t.join();
        }

        // Expected total numbers generated: 2 (already taken) + threadCount * callsPerThread
        int expectedSize = 2 + threadCount * callsPerThread;
        assertEquals("Total unique sequence numbers generated", expectedSize, results.size());

        // Verify that the generated numbers form a contiguous range from 1 to expectedSize
        for (long i = 1L; i <= expectedSize; i++) {
            assertTrue("Missing sequence number: " + i, results.contains(i));
        }
    }
}
