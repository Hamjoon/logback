package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.junit.Before;

import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BasicSequenceNumberGeneratorTest {

    private BasicSequenceNumberGenerator generator;

    @Before
    public void setUp() {
        generator = new BasicSequenceNumberGenerator();
    }

    /**
     * Verify that the very first call returns 1.
     */
    @Test
    public void testInitialSequenceNumberStartsAtOne() {
        long first = generator.nextSequenceNumber();
        assertEquals("First sequence number should be 1", 1L, first);
    }

    /**
     * Verify that successive calls increase the value by exactly one.
     */
    @Test
    public void testSequentialCallsIncrement() {
        long first = generator.nextSequenceNumber(); // 1
        long second = generator.nextSequenceNumber(); // 2
        long third = generator.nextSequenceNumber(); // 3

        assertEquals(1L, first);
        assertEquals(2L, second);
        assertEquals(3L, third);
    }

    /**
     * Verify that the generator is thread‑safe: when accessed from many threads
     * the returned numbers are unique, strictly increasing and the total count
     * matches the number of invocations.
     */
    @Test
    public void testThreadSafety() throws Exception {
        final int threadCount = 10;
        final int callsPerThread = 1000;
        final int totalCalls = threadCount * callsPerThread;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<List<Long>>> futures = new ArrayList<>();

        // Each thread records the numbers it obtains.
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                List<Long> local = new ArrayList<>(callsPerThread);
                for (int j = 0; j < callsPerThread; j++) {
                    local.add(generator.nextSequenceNumber());
                }
                return local;
            }));
        }

        // Gather all results.
        Set<Long> allValues = new HashSet<>(totalCalls);
        for (Future<List<Long>> f : futures) {
            List<Long> part = f.get(); // propagate any exception
            allValues.addAll(part);
        }

        executor.shutdownNow();
        assertTrue("All generated numbers should be unique", allValues.size() == totalCalls);
        // The highest value should be exactly totalCalls because we start counting at 1.
        long max = allValues.stream().mapToLong(Long::longValue).max().orElse(-1L);
        assertEquals("Maximum generated value should equal totalCalls", totalCalls, max);
        // The smallest value should be 1.
        long min = allValues.stream().mapToLong(Long::longValue).min().orElse(-1L);
        assertEquals("Minimum generated value should be 1", 1L, min);
    }

    /**
     * Verify that the class implements the expected interfaces.
     */
    @Test
    public void testImplementsInterfaces() {
        assertTrue("Should be instance of SequenceNumberGenerator",
                generator instanceof SequenceNumberGenerator);
        assertTrue("Should be instance of ContextAware",
                generator instanceof ContextAware);
    }

    /**
     * Verify that the ContextAware methods can be called without throwing.
     * We use null as the Context because the contract does not require a non‑null value.
     */
    @Test
    public void testContextAwareMethodsDoNotThrow() {
        // setContext(null) should be safe
        generator.setContext(null);
        // getContext should return null after the above call
        assertNull("Context should be null after setting null", generator.getContext());

        // The status‑related methods are inherited from ContextAwareBase.
        // They are no‑ops when no StatusManager is attached, but must not throw.
        generator.addInfo("info message");
        generator.addInfo("info with exception", new RuntimeException("test"));
        generator.addWarn("warn message");
        generator.addWarn("warn with exception", new IllegalStateException("test"));
        generator.addError("error message");
        generator.addError("error with exception", new IllegalArgumentException("test"));
        // No assertions – the test passes if no exception is thrown.
    }
}
