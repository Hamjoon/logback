package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link BasicSequenceNumberGenerator}.
 *
 * <p>Steps performed in this file:</p>
 * <ol>
 *   <li>List of all public methods (including inherited ones) with signatures.</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Identification of edge‑case / exceptional scenarios.</li>
 *   <li>Specific tests that target those edge cases.</li>
 *   <li>All tests are merged into this single test class.</li>
 * </ol>
 *
 * <p>Only APIs that appear in the supplied source code or in the
 * explicitly listed dependency signatures are used. No external mocking
 * of library classes is performed – only real objects are instantiated.</p>
 */
public class BasicSequenceNumberGeneratorTest {

    /* --------------------------------------------------------------
     * 1. PUBLIC METHOD LIST (including inherited methods)
     * --------------------------------------------------------------
     *
     * Declared in BasicSequenceNumberGenerator
     * -----------------------------------------
     * long nextSequenceNumber()
     *
     * Inherited from ContextAwareBase (implements ContextAware)
     * -------------------------------------------------------
     * void setContext(Context context)
     * Context getContext()
     * StatusManager getStatusManager()
     * void addStatus(Status status)
     * void addInfo(String msg)
     * void addInfo(String msg, Throwable ex)
     * void addWarn(String msg)
     * void addWarn(String msg, Throwable ex)
     * void addError(String msg)
     * void addError(String msg, Throwable ex)
     *
     * (All methods are public; constructors are omitted because the
     *  test suite focuses on behaviour rather than object creation.) 
     */

    /* --------------------------------------------------------------
     * 2. BASIC FUNCTIONAL TESTS
     * --------------------------------------------------------------
     */

    /** Verify that successive calls return monotonically increasing numbers
     * starting at 1. */
    @Test
    public void testNextSequenceNumberSequential() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        assertEquals(1L, gen.nextSequenceNumber());
        assertEquals(2L, gen.nextSequenceNumber());
        assertEquals(3L, gen.nextSequenceNumber());
    }

    /** Two independent generators must each start from 1. */
    @Test
    public void testMultipleInstancesIndependence() {
        BasicSequenceNumberGenerator gen1 = new BasicSequenceNumberGenerator();
        BasicSequenceNumberGenerator gen2 = new BasicSequenceNumberGenerator();

        assertEquals(1L, gen1.nextSequenceNumber());
        assertEquals(1L, gen2.nextSequenceNumber());

        assertEquals(2L, gen1.nextSequenceNumber());
        assertEquals(2L, gen2.nextSequenceNumber());
    }

    /** Basic usage of the ContextAwareBase API – ensure that set/get work
     * without throwing exceptions.  A real {@link Context} implementation is
     * not required for the purpose of this test; we simply verify that the
     * methods accept a non‑null argument and return the same reference. */
    @Test
    public void testContextAwareBaseSetGetContext() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        // Context is an abstract concept in the library; we use a minimal concrete
        // subclass created via an anonymous class because Context is a class (not an interface).
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        gen.setContext(dummyContext);
        assertSame(dummyContext, gen.getContext());
    }

    /* --------------------------------------------------------------
     * 3. EDGE‑CASE & EXCEPTION IDENTIFICATION
     * --------------------------------------------------------------
     *
     * The only stateful component is the internal {@link AtomicLong}
     * which:
     *   • starts at 0 and yields 1 on the first call,
     *   • may overflow from {@code Long.MAX_VALUE} to {@code Long.MIN_VALUE}
     *     (standard two‑s complement wrap‑around),
     *   • is accessed concurrently from multiple threads.
     *
     * No checked exceptions are thrown by the public API, however we
     * must verify correct behaviour in the overflow and concurrency
     * scenarios.
     */

    /* --------------------------------------------------------------
     * 4. EDGE‑CASE SPECIFIC TESTS
     * --------------------------------------------------------------
     */

    /** Force the internal AtomicLong to {@code Long.MAX_VALUE} and verify
     * that the next call wraps to {@code Long.MIN_VALUE}. */
    @Test
    public void testNextSequenceNumberOverflow() throws Exception {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        // Use reflection to replace the private final AtomicLong with one
        // initialized to Long.MAX_VALUE.
        Field atomicField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicField.setAccessible(true);
        atomicField.set(gen, new java.util.concurrent.atomic.AtomicLong(Long.MAX_VALUE));

        // First overflow: should return MIN_VALUE (i.e. -9223372036854775808L)
        long wrapped = gen.nextSequenceNumber();
        assertEquals(Long.MIN_VALUE, wrapped);

        // Subsequent call should be MIN_VALUE + 1
        assertEquals(Long.MIN_VALUE + 1, gen.nextSequenceNumber());
    }

    /** Stress test the generator with many concurrent threads
     * to ensure each returned value is unique and the total count matches
     * the number of invocations. */
    @Test
    public void testNextSequenceNumberThreadSafety() throws Exception {
        final int threadCount = 100;
        final int callsPerThread = 1000;
        final BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<Long> results = Collections.synchronizedSet(new HashSet<Long>());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // ensure all threads start together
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
        // Wait for completion
        doneLatch.await(30, TimeUnit.SECONDS);
        executor.shutdownNow();

        long expectedCount = (long) threadCount * callsPerThread;
        assertEquals("All generated numbers must be unique", expectedCount, results.size());

        // Verify that the smallest value is 1 and the largest is expectedCount
        assertTrue(results.contains(1L));
        assertTrue(results.contains(expectedCount));
    }

    /* --------------------------------------------------------------
     * 5. COMPLETE TEST FILE (already assembled above)
     * --------------------------------------------------------------
     */
}
