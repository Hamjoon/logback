package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;

public class BasicSequenceNumberGeneratorTest {

    /**
     * Lists all public methods (including inherited ones) of {@link BasicSequenceNumberGenerator}.
     *
     * <pre>
     *   - BasicSequenceNumberGenerator()
     *   - long nextSequenceNumber()
     *   - void setContext(Context context)               // from ContextAwareBase
     *   - Context getContext()                           // from ContextAwareBase
     *   - StatusManager getStatusManager()               // from ContextAwareBase
     *   - void addStatus(Status status)                  // from ContextAwareBase
     *   - void addInfo(String msg)                       // from ContextAwareBase
     *   - void addInfo(String msg, Throwable ex)        // from ContextAwareBase
     *   - void addWarn(String msg)                       // from ContextAwareBase
     *   - void addWarn(String msg, Throwable ex)        // from ContextAwareBase
     *   - void addError(String msg)                      // from ContextAwareBase
     *   - void addError(String msg, Throwable ex)       // from ContextAwareBase
     * </pre>
     *
     * The test suite below focuses on the behaviour of the two methods that are
     * actually implemented in this class: the constructor and {@code nextSequenceNumber()}.
     */
    
    /*** 1. Basic functionality tests ***/

    @Test
    public void testConstructorCreatesFreshGenerator() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        // The first call must return 1 because the internal AtomicLong starts at 0.
        long first = gen.nextSequenceNumber();
        assertEquals("First sequence number should be 1", 1L, first);
    }

    @Test
    public void testSequenceMonotonicallyIncrements() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        long previous = gen.nextSequenceNumber(); // 1
        for (int i = 0; i < 10; i++) {
            long current = gen.nextSequenceNumber();
            assertEquals("Sequence should increment by 1", previous + 1, current);
            previous = current;
        }
    }

    /*** 2. Edge‑case tests ***/

    @Test
    public void testOverflowBehaviour() throws Exception {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        // Use reflection to set the private AtomicLong to Long.MAX_VALUE - 1
        Field atomicField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicField.setAccessible(true);
        java.util.concurrent.atomic.AtomicLong atomicLong =
                (java.util.concurrent.atomic.AtomicLong) atomicField.get(gen);
        atomicLong.set(Long.MAX_VALUE - 1);

        // First increment -> Long.MAX_VALUE
        long value1 = gen.nextSequenceNumber();
        assertEquals("Value before overflow should be Long.MAX_VALUE", Long.MAX_VALUE, value1);

        // Second increment -> wraps to Long.MIN_VALUE
        long value2 = gen.nextSequenceNumber();
        assertEquals("Value after overflow should wrap to Long.MIN_VALUE", Long.MIN_VALUE, value2);

        // Third increment -> Long.MIN_VALUE + 1
        long value3 = gen.nextSequenceNumber();
        assertEquals("Value after wrap should continue increasing", Long.MIN_VALUE + 1, value3);
    }

    /*** 3. Concurrency test ***/

    @Test
    public void testThreadSafetyUnderConcurrentAccess() throws InterruptedException {
        final BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        final int threadCount = 8;
        final int callsPerThread = 10_000;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final Set<Long> results = Collections.synchronizedSet(new HashSet<Long>());

        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // make all threads start together
                    for (int i = 0; i < callsPerThread; i++) {
                        long seq = generator.nextSequenceNumber();
                        results.add(seq);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();
        executor.shutdownNow();

        int expectedCount = threadCount * callsPerThread;
        assertEquals("All generated numbers must be unique",
                     expectedCount, results.size());

        // Verify that the generated numbers form a contiguous range [1, expectedCount]
        for (long i = 1L; i <= expectedCount; i++) {
            assertTrue("Missing sequence number: " + i, results.contains(i));
        }
    }

    /*** 4. Inherited ContextAware behaviour (sanity check) ***/

    @Test
    public void testContextAwareMethodsWorkWithoutException() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        // getContext() should initially be null
        assertNull("Initial context should be null", gen.getContext());

        // setContext(null) must not throw an exception and getContext() must still be null
        gen.setContext(null);
        assertNull("Context after setting null should still be null", gen.getContext());

        // As we do not have a concrete Context implementation in the test classpath,
        // we only verify that the methods are callable without NPE.
    }
}
