package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * JUnit 4 test suite for {@link BasicSequenceNumberGenerator}.
 * <p>
 * The test cases cover:
 * <ul>
 *   <li>All public methods inherited from {@link ContextAwareBase} and declared in {@link SequenceNumberGenerator}.</li>
 *   <li>Normal functionality of {@code nextSequenceNumber()}.</li>
 *   <li>Thread‑safety of the sequence generator.</li>
 *   <li>Overflow handling of the underlying {@link AtomicLong} (via reflection).</li>
 *   <li>Behaviour when {@code null} values are supplied to the ContextAware methods.</li>
 * </ul>
 */
public class BasicSequenceNumberGeneratorTest {

    /* --------------------------------------------------------------------- */
    /*  List of public methods (including inherited)                         */
    /* --------------------------------------------------------------------- */
    // From ContextAwareBase (public)
    //   void setContext(Context context)
    //   Context getContext()
    //   StatusManager getStatusManager()
    //   void addStatus(Status status)
    //   void addInfo(String msg)
    //   void addInfo(String msg, Throwable ex)
    //   void addWarn(String msg)
    //   void addWarn(String msg, Throwable ex)
    //   void addError(String msg)
    //   void addError(String msg, Throwable ex)
    // From SequenceNumberGenerator
    //   long nextSequenceNumber()

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNextSequenceNumberIncrements() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        long first = gen.nextSequenceNumber();
        long second = gen.nextSequenceNumber();
        assertEquals(first + 1, second);
        assertTrue(first > 0);
    }

    @Test
    public void testSetAndGetContext_WithNull() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        // initially the context should be null
        assertNull(gen.getContext());

        // setting null should keep it null and not throw
        gen.setContext(null);
        assertNull(gen.getContext());
    }

    @Test
    public void testAddInfo_WithNullMessage() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        // The method should accept a null message without throwing an exception.
        gen.addInfo(null);
        // No assertion needed – the test passes if no exception is thrown.
    }

    @Test
    public void testAddInfo_WithThrowable() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        Throwable t = new RuntimeException("test");
        gen.addInfo("info with throwable", t);
        // No exception expected.
    }

    @Test
    public void testAddWarn_WithNullMessage() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        gen.addWarn(null);
    }

    @Test
    public void testAddWarn_WithThrowable() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        Throwable t = new IllegalStateException("warn");
        gen.addWarn("warn with throwable", t);
    }

    @Test
    public void testAddError_WithNullMessage() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        gen.addError(null);
    }

    @Test
    public void testAddError_WithThrowable() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        Throwable t = new IllegalArgumentException("error");
        gen.addError("error with throwable", t);
    }

    @Test
    public void testAddStatus_WithNull() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        // Passing null should be tolerated.
        gen.addStatus(null);
    }

    @Test
    public void testGetStatusManager_ReturnsNullByDefault() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        // ContextAwareBase does not initialise a StatusManager, so the default is null.
        assertNull(gen.getStatusManager());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case & concurrency tests                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNextSequenceNumberThreadSafety() throws Exception {
        final BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        final int threadCount = 10;
        final int perThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final Set<Long> results = ConcurrentHashMap.newKeySet();

        Callable<Void> task = () -> {
            for (int i = 0; i < perThread; i++) {
                long v = gen.nextSequenceNumber();
                results.add(v);
            }
            return null;
        };

        // launch tasks
        for (int i = 0; i < threadCount; i++) {
            executor.submit(task);
        }
        executor.shutdown();
        assertTrue("Executor did not terminate in time", executor.awaitTermination(5, TimeUnit.SECONDS));

        // Verify we have exactly threadCount * perThread distinct values
        assertEquals(threadCount * perThread, results.size());

        // Verify that the sequence contains the contiguous range 1 .. N
        long max = threadCount * perThread;
        for (long expected = 1; expected <= max; expected++) {
            assertTrue("Missing sequence number: " + expected, results.contains(expected));
        }
    }

    @Test
    public void testNextSequenceNumberOverflow() throws Exception {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        // Use reflection to set the private AtomicLong to Long.MAX_VALUE - 1
        Field atomicLongField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicLongField.setAccessible(true);
        AtomicLong atomicLong = (AtomicLong) atomicLongField.get(gen);
        atomicLong.set(Long.MAX_VALUE - 1L);

        // First call should return Long.MAX_VALUE
        long first = gen.nextSequenceNumber();
        assertEquals(Long.MAX_VALUE, first);

        // Second call should wrap around to Long.MIN_VALUE
        long second = gen.nextSequenceNumber();
        assertEquals(Long.MIN_VALUE, second);
    }
}
