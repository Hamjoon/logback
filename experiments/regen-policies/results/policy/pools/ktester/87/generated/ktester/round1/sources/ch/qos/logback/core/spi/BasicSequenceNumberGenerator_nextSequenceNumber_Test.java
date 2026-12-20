package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

class BasicSequenceNumberGenerator_nextSequenceNumber_Test {

    private BasicSequenceNumberGenerator generator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        generator = new BasicSequenceNumberGenerator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple class.
        generator = null;
    }

    @Test
    @DisplayName("First call returns 1")
    void firstCallReturnsOne() {
        long seq = generator.nextSequenceNumber();
        assertEquals(1L, seq, "The first sequence number should be 1");
    }

    @Test
    @DisplayName("Subsequent calls increment monotonically")
    void subsequentCallsIncrement() {
        // 1
        long first = generator.nextSequenceNumber();
        // 2
        long second = generator.nextSequenceNumber();
        // 3
        long third = generator.nextSequenceNumber();
        assertEquals(1L, first, "First call should return 1");
        assertEquals(2L, second, "Second call should return 2");
        assertEquals(3L, third, "Third call should return 3");
    }

    @Test
    @DisplayName("Generator is thread‑safe and produces a contiguous sequence")
    void concurrentAccessProducesContiguousSequence() throws InterruptedException, ExecutionException {
        final int threadCount = 20;
        final int callsPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        // Submit tasks that invoke nextSequenceNumber() repeatedly.
        Callable<long[]> task = () -> {
            long[] results = new long[callsPerThread];
            for (int i = 0; i < callsPerThread; i++) {
                results[i] = generator.nextSequenceNumber();
            }
            return results;
        };
        // Launch all tasks.
        @SuppressWarnings("unchecked")
        Future<long[]>[] futures = new Future[threadCount];
        for (int i = 0; i < threadCount; i++) {
            futures[i] = executor.submit(task);
        }
        // Gather all results.
        long[] allValues = new long[threadCount * callsPerThread];
        int pos = 0;
        for (Future<long[]> future : futures) {
            long[] part = future.get();
            System.arraycopy(part, 0, allValues, pos, part.length);
            pos += part.length;
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // Verify that we have a complete, gap‑free sequence from 1 to N.
        long expectedCount = threadCount * (long) callsPerThread;
        assertEquals(expectedCount, allValues.length, "Unexpected total number of generated values");
        // Sort to make order deterministic for verification.
        java.util.Arrays.sort(allValues);
        for (int i = 0; i < allValues.length; i++) {
            // make effectively final for the lambda
            final int idx = i;
            assertEquals(idx + 1L, allValues[idx], () -> "Sequence mismatch at position " + idx + ". Expected " + (idx + 1) + " but got " + allValues[idx]);
        }
    }

    @Test
    @DisplayName("Sequential increments up to the 10th call")
    void sequentialIncrements_TenthCallReturnsTen() {
        // invoke nine times to reach 9
        IntStream.rangeClosed(1, 9).forEach(i -> assertEquals(i, generator.nextSequenceNumber(), "Unexpected value at call " + i));
        // the tenth call must return 10
        long tenth = generator.nextSequenceNumber();
        assertEquals(10L, tenth, "The tenth call should return 10");
    }

    @Test
    @DisplayName("Overflow behaviour: Long.MAX_VALUE then Long.MIN_VALUE")
    void overflowBehavior_WrapAround() throws Exception {
        // Use reflection to replace the internal AtomicLong with a value close to overflow.
        Field atomicLongField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicLongField.setAccessible(true);
        // Set to Long.MAX_VALUE - 1
        atomicLongField.set(generator, new AtomicLong(Long.MAX_VALUE - 1));
        // First call: should return Long.MAX_VALUE
        long first = generator.nextSequenceNumber();
        assertEquals(Long.MAX_VALUE, first, "When the internal counter is Long.MAX_VALUE-1, the first increment should yield Long.MAX_VALUE");
        // Second call: overflow to Long.MIN_VALUE
        long second = generator.nextSequenceNumber();
        assertEquals(Long.MIN_VALUE, second, "After reaching Long.MAX_VALUE, the next increment must wrap to Long.MIN_VALUE");
    }

    @Test
    @DisplayName("Multiple instances maintain independent counters")
    void multipleInstancesIndependence() {
        BasicSequenceNumberGenerator genA = new BasicSequenceNumberGenerator();
        BasicSequenceNumberGenerator genB = new BasicSequenceNumberGenerator();
        // First call on each instance should be 1
        assertEquals(1L, genA.nextSequenceNumber(), "First call on instance A should be 1");
        assertEquals(1L, genB.nextSequenceNumber(), "First call on instance B should be 1");
        // Second call on A should be 2, B should still be at 1 (already called once)
        assertEquals(2L, genA.nextSequenceNumber(), "Second call on instance A should be 2");
        assertEquals(2L, genB.nextSequenceNumber(), "Second call on instance B should be 2");
    }

    @Test
    @DisplayName("High‑concurrency stress: 100 000 unique values")
    void highConcurrencyStress_100kUniqueValues() throws InterruptedException, ExecutionException {
        final int threadCount = 100;
        // total = 100,000
        final int callsPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Callable<List<Long>> task = () -> {
            List<Long> local = new ArrayList<>(callsPerThread);
            for (int i = 0; i < callsPerThread; i++) {
                local.add(generator.nextSequenceNumber());
            }
            return local;
        };
        @SuppressWarnings("unchecked")
        Future<List<Long>>[] futures = new Future[threadCount];
        for (int i = 0; i < threadCount; i++) {
            futures[i] = executor.submit(task);
        }
        // Collect all results into a thread‑safe set
        Set<Long> allValues = ConcurrentHashMap.newKeySet(threadCount * callsPerThread);
        for (Future<List<Long>> f : futures) {
            allValues.addAll(f.get());
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // Verify cardinality and range
        long expectedSize = (long) threadCount * callsPerThread;
        assertEquals(expectedSize, allValues.size(), "All generated values must be unique; expected " + expectedSize + " distinct numbers");
        // The minimal and maximal values should be exactly 1 and expectedSize
        assertTrue(allValues.contains(1L), "Set must contain the first value 1");
        assertTrue(allValues.contains(expectedSize), "Set must contain the last value " + expectedSize);
    }

    @Test
    @DisplayName("Null internal AtomicLong leads to NullPointerException")
    void nullAtomicLong_throwsNPE() throws Exception {
        // Force the private final field to null via reflection.
        Field atomicLongField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicLongField.setAccessible(true);
        atomicLongField.set(generator, null);
        // The method should now throw NPE when trying to invoke incrementAndGet().
        assertThrows(NullPointerException.class, () -> generator.nextSequenceNumber(), "Calling nextSequenceNumber() with a null AtomicLong must throw NullPointerException");
    }

    @ParameterizedTest(name = "First call returns {0}")
    @ValueSource(longs = { 1L })
    @DisplayName("Parameterized test for first invocation")
    void firstInvocationParameterized(long expected) {
        long actual = generator.nextSequenceNumber();
        assertEquals(expected, actual, "First invocation should return " + expected);
    }

    @ParameterizedTest(name = "Second call returns {0}")
    @ValueSource(longs = { 2L })
    @DisplayName("Parameterized test for second invocation")
    void secondInvocationParameterized(long expected) {
        // first = 1
        generator.nextSequenceNumber();
        // second
        long actual = generator.nextSequenceNumber();
        assertEquals(expected, actual, "Second invocation should return " + expected);
    }
}
