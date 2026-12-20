package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link BasicSequenceNumberGenerator}.
 *
 * <p>The test class verifies:
 * <ul>
 *   <li>the initial value returned by {@code nextSequenceNumber()},</li>
 *   <li>strict monotonic increase on successive calls,</li>
 *   <li>wrap‑around behaviour when the internal counter reaches {@code Long.MAX_VALUE},</li>
 *   <li>thread‑safety and atomicity under concurrent access.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used; the class under test is instantiated
 * directly, and reflection is employed only to inject a specific internal state for
 * the overflow test (which is permissible because the field is part of the class
 * under test).</p>
 */
public class BasicSequenceNumberGeneratorTest {

    /**
     * Verify that the very first call returns {@code 1}. The underlying
     * {@link java.util.concurrent.atomic.AtomicLong} is initialized to {@code 0},
     * therefore {@code incrementAndGet()} should yield {@code 1}.
     */
    @Test
    public void testFirstSequenceNumberIsOne() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        long first = generator.nextSequenceNumber();
        assertEquals("The first sequence number should be 1", 1L, first);
    }

    /**
     * Verify that successive calls produce a strictly increasing sequence.
     */
    @Test
    public void testSequentialIncrements() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        long previous = generator.nextSequenceNumber(); // 1
        for (int i = 0; i < 10; i++) {
            long current = generator.nextSequenceNumber();
            assertThat("Sequence must increase by 1", current, is(previous + 1));
            previous = current;
        }
    }

    /**
     * Verify the wrap‑around behaviour when the internal counter reaches
     * {@code Long.MAX_VALUE}. {@link java.util.concurrent.atomic.AtomicLong#incrementAndGet()}
     * wraps to {@code Long.MIN_VALUE} on overflow, and the generator should expose the same
     * value.
     *
     * <p>We set the private {@code atomicLong} field to {@code Long.MAX_VALUE}
     * via reflection, then invoke {@code nextSequenceNumber()} and assert the result.</p>
     */
    @Test
    public void testOverflowWrapAround() throws Exception {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        // Use reflection to set the private AtomicLong to Long.MAX_VALUE
        Field atomicLongField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicLongField.setAccessible(true);
        java.util.concurrent.atomic.AtomicLong atomicLong = (java.util.concurrent.atomic.AtomicLong) atomicLongField.get(generator);
        atomicLong.set(Long.MAX_VALUE);

        long wrapped = generator.nextSequenceNumber();
        assertEquals("After overflow the sequence should wrap to Long.MIN_VALUE", Long.MIN_VALUE, wrapped);
    }

    /**
     * Stress test the generator with many concurrent threads to ensure that
     * each call to {@code nextSequenceNumber()} yields a unique value and that no
     * numbers are lost or duplicated.
     *
     * <p>The test creates {@code threadCount} threads, each performing {@code callsPerThread}
     * invocations. After all threads finish, the total number of distinct values
     * collected must equal {@code threadCount * callsPerThread} and the set must
     * contain a contiguous range (except for possible overflow, which is not reached
     * in this test).</p>
     */
    @Test
    public void testThreadSafetyUnderHighConcurrency() throws InterruptedException {
        final int threadCount = 20;
        final int callsPerThread = 5000;
        final BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        final Set<Long> results = java.util.Collections.synchronizedSet(new HashSet<Long>());
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final AtomicInteger errors = new AtomicInteger(0);

        Runnable task = () -> {
            try {
                startLatch.await(); // ensure all threads start together
                for (int i = 0; i < callsPerThread; i++) {
                    long value = generator.nextSequenceNumber();
                    if (!results.add(value)) {
                        // duplicate detected
                        errors.incrementAndGet();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                errors.incrementAndGet();
            } finally {
                doneLatch.countDown();
            }
        };

        // launch threads
        for (int i = 0; i < threadCount; i++) {
            new Thread(task, "SeqGen-Worker-" + i).start();
        }

        // release all workers
        startLatch.countDown();

        // wait for completion
        doneLatch.await();

        int expectedCount = threadCount * callsPerThread;
        assertEquals("All generated numbers must be unique", 0, errors.get());
        assertEquals("Total amount of generated numbers", expectedCount, results.size());

        // Verify that the numbers form a contiguous range starting at 1
        long min = results.stream().min(Long::compare).orElseThrow(() -> new AssertionError("No values generated"));
        long max = results.stream().max(Long::compare).orElseThrow(() -> new AssertionError("No values generated"));
        assertEquals("Minimum generated value should be 1", 1L, min);
        assertEquals("Maximum generated value should be equal to total count", (long) expectedCount, max);
    }
}
