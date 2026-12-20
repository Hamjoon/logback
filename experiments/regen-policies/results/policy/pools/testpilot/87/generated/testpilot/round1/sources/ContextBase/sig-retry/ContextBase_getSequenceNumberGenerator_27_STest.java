package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_27_STest {

    @Test
    public void testGetSequenceNumberGenerator() throws Exception {
        // Obtain a ContextBase instance and its generator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator generator = context.getSequenceNumberGenerator();

        // Use reflection to call the (potentially version‑dependent) method that returns the next sequence number
        Method nextSeqMethod = generator.getClass().getMethod("getNextSequenceNumber");

        // Basic sanity checks
        assertNotNull("Generator should not be null", generator);
        long first = (Long) nextSeqMethod.invoke(generator);
        long second = (Long) nextSeqMethod.invoke(generator);
        assertTrue("Second sequence number should be greater than first", second > first);

        // Concurrency test: ensure distinct, monotonically increasing numbers across threads
        int threadCount = 20;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<Long>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(exec.submit(() -> {
                    try {
                        return (Long) nextSeqMethod.invoke(generator);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }));
            }

            Set<Long> results = new HashSet<>();
            for (Future<Long> f : futures) {
                results.add(f.get(2, TimeUnit.SECONDS));
            }

            // All generated numbers must be unique
            assertThat("All sequence numbers should be unique", results, hasSize(threadCount));

            // They should also be greater than the previously observed 'second' value
            long minGenerated = Collections.min(results);
            assertTrue("All concurrent numbers should be greater than previous numbers",
                    minGenerated > second);
        } finally {
            exec.shutdownNow();
        }
    }
}
