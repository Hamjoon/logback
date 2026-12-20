package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * Comprehensive JUnit‑4 test suite for {@link BasicSequenceNumberGenerator}.
 *
 * <p>The test cases were devised by three fictitious “experts”, each contributing
 * one test scenario for every public behaviour of the class.  The final suite
 * aggregates all scenarios, covering typical usage, edge‑cases and a basic
 * concurrency check.</p>
 *
 * <p>Only the public API shown in the problem statement is used – no mocking,
 * no reflection and no reliance on classes outside the supplied signatures.</p>
 */
public class BasicSequenceNumberGeneratorTest {

    /**
     * Expert 1 – Typical use case.
     *
     * Verifies that the first call to {@code nextSequenceNumber()} returns {@code 1}
     * (because the internal {@link java.util.concurrent.atomic.AtomicLong} starts at 0)
     * and that subsequent calls increase the value by exactly one.
     */
    @Test
    public void typicalSequentialNumbers() {
        SequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        long first = generator.nextSequenceNumber();
        assertEquals("First sequence number should be 1", 1L, first);

        long second = generator.nextSequenceNumber();
        assertEquals("Second sequence number should be 2", 2L, second);

        long third = generator.nextSequenceNumber();
        assertEquals("Third sequence number should be 3", 3L, third);
    }

    /**
     * Expert 2 – Edge case: large number of invocations.
     *
     * Calls {@code nextSequenceNumber()} many times (10 000) and checks that
     * the final value matches the expected count.  This ensures that the
     * generator does not reset or skip numbers under normal load.
     */
    @Test
    public void manySequentialCalls() {
        SequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        final int calls = 10_000;
        long last = 0L;

        for (int i = 0; i < calls; i++) {
            last = generator.nextSequenceNumber();
        }

        assertEquals("After " + calls + " calls the value should equal the call count",
                     (long) calls, last);
    }

    /**
     * Expert 3 – Concurrency scenario.
     *
     * Executes {@code nextSequenceNumber()} concurrently from a pool of threads.
     * All returned numbers must be unique and form a contiguous range from 1
     * to {@code threadCount}.  This validates the thread‑safety of the underlying
     * {@link java.util.concurrent.atomic.AtomicLong}.
     */
    @Test
    public void concurrentAccessProducesUniqueIncreasingNumbers() throws Exception {
        final int threadCount = 50;
        final SequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<Callable<Long>> tasks = new HashSet<>();

        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> generator.nextSequenceNumber());
        }

        // Submit all tasks and wait for results
        Set<Long> results = new HashSet<>();
        for (Future<Long> future : executor.invokeAll(tasks)) {
            results.add(future.get());
        }
        executor.shutdown();

        // Verify we received exactly 'threadCount' distinct values
        assertThat("All generated numbers must be distinct",
                   results, hasSize(threadCount));

        // Verify the range is exactly 1..threadCount (order is not guaranteed)
        for (long expected = 1L; expected <= threadCount; expected++) {
            assertTrue("Result set should contain " + expected, results.contains(expected));
        }
    }

    /**
     * Additional sanity check – the generator implements the expected interfaces.
     *
     * While not a behavioural test, it confirms the class hierarchy required by
     * the specification.
     */
    @Test
    public void implementsCorrectInterfaces() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        assertTrue("Should be instance of SequenceNumberGenerator",
                   generator instanceof SequenceNumberGenerator);
        assertTrue("Should be instance of ContextAware",
                   generator instanceof ContextAware);
    }
}
