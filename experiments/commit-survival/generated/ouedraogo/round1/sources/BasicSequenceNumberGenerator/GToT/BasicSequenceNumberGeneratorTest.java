package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * JUnit‑4 test suite for {@link BasicSequenceNumberGenerator}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>the public API of {@code BasicSequenceNumberGenerator} (only {@code nextSequenceNumber()})</li>
 *   <li>basic functional behaviour (starting from 1, monotonic increase)</li>
 *   <li>edge‑case handling – overflow of {@code long}</li>
 *   <li>concurrent usage to verify thread‑safety of the underlying {@link java.util.concurrent.atomic.AtomicLong}</li>
 * </ul>
 *
 * <p>No mocking libraries are used; real objects are instantiated directly as required
 * by the problem statement.</p>
 */
public class BasicSequenceNumberGeneratorTest {

    /**
     * Helper that uses reflection to set the internal {@code AtomicLong} to a desired value.
     *
     * @param generator the instance whose internal counter will be altered
     * @param value the long value to set
     * @throws Exception if reflection fails
     */
    private void setInternalCounter(BasicSequenceNumberGenerator generator, long value) throws Exception {
        Field atomicLongField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicLongField.setAccessible(true);
        java.util.concurrent.atomic.AtomicLong atomicLong = (java.util.concurrent.atomic.AtomicLong) atomicLongField.get(generator);
        // AtomicLong does not expose a direct set method that is visible via reflection,
        // but we can use its public set method.
        atomicLong.set(value);
    }

    // -------------------------------------------------------------------------
    // 1. Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void testNextSequenceNumber_StartsAtOne() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        long first = gen.nextSequenceNumber();
        assertEquals("The first sequence number should be 1", 1L, first);
    }

    @Test
    public void testNextSequenceNumber_IncrementsMonotonically() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        long previous = gen.nextSequenceNumber(); // should be 1
        for (int i = 2; i <= 10; i++) {
            long current = gen.nextSequenceNumber();
            assertEquals("Sequence should increment by 1", i, current);
            assertTrue("Current value must be greater than previous", current > previous);
            previous = current;
        }
    }

    // -------------------------------------------------------------------------
    // 2. Edge‑case: overflow handling
    // -------------------------------------------------------------------------

    @Test
    public void testNextSequenceNumber_OverflowWrapsToLongMinValue() throws Exception {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        // Set the internal counter to Long.MAX_VALUE - 1, so the next call returns Long.MAX_VALUE
        setInternalCounter(gen, Long.MAX_VALUE - 1L);
        long valueBeforeOverflow = gen.nextSequenceNumber();
        assertEquals("Value just before overflow should be Long.MAX_VALUE - 1 + 1",
                     Long.MAX_VALUE, valueBeforeOverflow);

        // The following call must overflow to Long.MIN_VALUE
        long overflowedValue = gen.nextSequenceNumber();
        assertEquals("After overflow the value should be Long.MIN_VALUE", Long.MIN_VALUE, overflowedValue);
    }

    // -------------------------------------------------------------------------
    // 3. Concurrency / thread safety test
    // -------------------------------------------------------------------------

    @Test
    public void testNextSequenceNumber_ConcurrentAccessProducesUniqueValues() throws Exception {
        final int threadCount = 20;
        final int callsPerThread = 5000;
        final BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        Set<Long> results = Collections.synchronizedSet(new HashSet<Long>());

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // make all threads start together
                    for (int j = 0; j < callsPerThread; j++) {
                        long v = gen.nextSequenceNumber();
                        results.add(v);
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
        // Wait for all to finish
        doneLatch.await();
        executor.shutdownNow();

        int expectedCount = threadCount * callsPerThread;
        assertEquals("All generated numbers must be unique and count must match calls made",
                     expectedCount, results.size());

        // Verify that the sequence is indeed continuous (no gaps) despite concurrency.
        // The smallest value should be 1 and the largest should be expectedCount.
        long min = results.stream().min(Long::compare).orElse(-1L);
        long max = results.stream().max(Long::compare).orElse(-1L);
        assertEquals("Minimum generated value should be 1", 1L, min);
        assertEquals("Maximum generated value should equal total calls", expectedCount, max);
    }

    // -------------------------------------------------------------------------
    // 4. Inherited ContextAware behavior (sanity check – not strictly required,
    //    but ensures the object can be used as a ContextAware without NPEs)
    // -------------------------------------------------------------------------

    @Test
    public void testContextAwareMethods_DoNotThrow() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        // The default implementation in ContextAwareBase simply stores the context
        // or logs a status; we just verify that the calls succeed.
        gen.addInfo("info message");
        gen.addWarn("warn message");
        gen.addError("error message");

        // Setting and getting a dummy context
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
            @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
            @Override public StatusManager getStatusManager() { return null; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public boolean isStopped() { return false; }
        };
        gen.setContext(dummyContext);
        assertSame("The context retrieved should be the one we set", dummyContext, gen.getContext());
    }
}
