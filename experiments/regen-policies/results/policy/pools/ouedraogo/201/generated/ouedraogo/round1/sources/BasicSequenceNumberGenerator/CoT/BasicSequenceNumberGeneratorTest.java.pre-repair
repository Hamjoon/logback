package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import static org.junit.Assert.*;

public class BasicSequenceNumberGeneratorTest {

    private BasicSequenceNumberGenerator generator;

    @Before
    public void setUp() {
        generator = new BasicSequenceNumberGenerator();
    }

    /** --------------------------------------------------------------------
     *  1. List of public methods (including inherited ones) that are relevant for
     *     testing this class.
     *  --------------------------------------------------------------------
     *
     *  - long nextSequenceNumber()
     *  - void setContext(Context context)               (inherited from ContextAwareBase)
     *  - Context getContext()                           (inherited from ContextAwareBase)
     *  - StatusManager getStatusManager()               (inherited from ContextAwareBase)
     *  - void addStatus(Status status)                 (inherited from ContextAwareBase)
     *  - void addInfo(String msg)                      (inherited from ContextAwareBase)
     *  - void addInfo(String msg, Throwable ex)        (inherited from ContextAwareBase)
     *  - void addWarn(String msg)                      (inherited from ContextAwareBase)
     *  - void addWarn(String msg, Throwable ex)        (inherited from ContextAwareBase)
     *  - void addError(String msg)                     (inherited from ContextAwareBase)
     *  - void addError(String msg, Throwable ex)       (inherited from ContextAwareBase)
     *
     *  The functional behaviour we need to verify for this kata is the
     *  `nextSequenceNumber()` method.  The other inherited methods are simple
     *  delegations to the context/status manager and do not contain logic that
     *  can fail; therefore they are not exercised here.
     */

    /** --------------------------------------------------------------------
     *  2. Basic functional test cases for `nextSequenceNumber()`
     *  --------------------------------------------------------------------
     */

    @Test
    public void shouldReturnOneOnFirstCall() {
        long first = generator.nextSequenceNumber();
        assertEquals("First call should return 1", 1L, first);
    }

    @Test
    public void shouldIncrementMonotonically() {
        long first = generator.nextSequenceNumber(); // 1
        long second = generator.nextSequenceNumber(); // 2
        long third = generator.nextSequenceNumber(); // 3

        assertEquals(1L, first);
        assertEquals(2L, second);
        assertEquals(3L, third);
        assertTrue("Sequence must be strictly increasing", third > second && second > first);
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case tests
     *     * overflow behaviour (AtomicLong wraps to Long.MIN_VALUE)
     *     * concurrent access – uniqueness and monotonicity under contention
     *  --------------------------------------------------------------------
     */

    @Test
    public void shouldWrapAroundWhenLongMaxValueIsReached() throws Exception {
        // Use reflection to set the internal AtomicLong to Long.MAX_VALUE - 1
        Field atomicField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicField.setAccessible(true);
        java.util.concurrent.atomic.AtomicLong atomicLong = (java.util.concurrent.atomic.AtomicLong) atomicField.get(generator);
        atomicLong.set(Long.MAX_VALUE - 1);

        // First call -> Long.MAX_VALUE
        long max = generator.nextSequenceNumber();
        assertEquals(Long.MAX_VALUE, max);

        // Second call -> overflow to Long.MIN_VALUE
        long overflow = generator.nextSequenceNumber();
        assertEquals(Long.MIN_VALUE, overflow);

        // Third call -> Long.MIN_VALUE + 1
        long afterOverflow = generator.nextSequenceNumber();
        assertEquals(Long.MIN_VALUE + 1, afterOverflow);
    }

    @Test
    public void shouldGenerateUniqueNumbersUnderConcurrentAccess() throws Exception {
        final int threadCount = 20;
        final int callsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<Long> results = ConcurrentHashMap.newKeySet();

        Callable<Void> task = () -> {
            for (int i = 0; i < callsPerThread; i++) {
                long seq = generator.nextSequenceNumber();
                // store the result; if a duplicate appears the set will already contain it
                assertTrue("Duplicate sequence number detected", results.add(seq));
            }
            return null;
        };

        // submit tasks
        for (int i = 0; i < threadCount; i++) {
            executor.submit(task);
        }

        executor.shutdown();
        boolean terminated = executor.awaitTermination(10, TimeUnit.SECONDS);
        assertTrue("Executor did not terminate in time", terminated);

        // Verify total count
        int expectedTotal = threadCount * callsPerThread;
        assertEquals("Total generated numbers must match expected count", expectedTotal, results.size());

        // Verify monotonicity of the *global* sequence (the smallest should be 1)
        long min = results.stream().mapToLong(Long::longValue).min().orElseThrow(() -> new AssertionError("No values"));
        assertEquals(1L, min);
    }

    /** --------------------------------------------------------------------
     *  4. Additional sanity checks for inherited ContextAware methods
     *  (they are simple delegations; we just make sure they do not throw)
     *  --------------------------------------------------------------------
     */

    @Test
    public void contextAwareMethodsShouldNotThrow() {
        // The actual Context implementation is not required for this test.
        // Passing null is allowed by the contract of ContextAwareBase.
        generator.setContext(null);
        assertNull("Context should be null when not set", generator.getContext());

        // Status manager is also lazily created; just ensure the call succeeds.
        assertNotNull("StatusManager must not be null", generator.getStatusManager());

        // The add* methods are void; we simply call them to ensure no UnexpectedException.
        generator.addInfo("info message");
        generator.addWarn("warn message");
        generator.addError("error message");
    }
}
