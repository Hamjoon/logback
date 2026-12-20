package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

class BasicSequenceNumberGenerator_nextSequenceNumber_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private BasicSequenceNumberGenerator generator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new generator before each test to guarantee isolation.
        generator = new BasicSequenceNumberGenerator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference – helps the GC in long test suites.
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
    void subsequentCallsIncrementMonotonically() {
        // 1
        long first = generator.nextSequenceNumber();
        // 2
        long second = generator.nextSequenceNumber();
        // 3
        long third = generator.nextSequenceNumber();
        assertAll(() -> assertEquals(1L, first, "First call should return 1"), () -> assertEquals(2L, second, "Second call should return 2"), () -> assertEquals(3L, third, "Third call should return 3"));
    }

    @Test
    @DisplayName("Concurrent calls produce a contiguous sequence without gaps")
    void concurrentCallsProduceContiguousSequence() throws InterruptedException, ExecutionException {
        final int threadCount = 20;
        final int callsPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Callable<List<Long>>> tasks = new ArrayList<>();
        // Each task waits on the latch, then performs a number of calls.
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                // ensure all threads start together
                startLatch.await();
                List<Long> local = new ArrayList<>(callsPerThread);
                for (int j = 0; j < callsPerThread; j++) {
                    local.add(generator.nextSequenceNumber());
                }
                return local;
            });
        }
        // Submit tasks
        List<Future<List<Long>>> futures = tasks.stream().map(executor::submit).collect(Collectors.toList());
        // Release all threads simultaneously
        startLatch.countDown();
        // Gather results
        List<Long> allValues = new ArrayList<>(threadCount * callsPerThread);
        for (Future<List<Long>> f : futures) {
            allValues.addAll(f.get());
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in a timely manner");
        // Verify we have exactly the expected number of distinct values
        assertEquals(threadCount * callsPerThread, allValues.size(), "Total number of generated values is incorrect");
        // Verify the set of values is exactly 1..N with no duplicates or gaps
        List<Long> sorted = allValues.stream().sorted().collect(Collectors.toList());
        for (int i = 0; i < sorted.size(); i++) {
            // must be final for lambda
            final long expected = i + 1L;
            // capture index as final
            final int index = i;
            assertEquals(expected, sorted.get(i), () -> "Sequence mismatch at position " + index + ": expected " + expected);
        }
    }

    @Test
    @DisplayName("New instance starts from initial value (independent of previous instances)")
    void newInstanceStartsFromOne() {
        // First generator already used in @BeforeEach – we consume a few values.
        // 1
        generator.nextSequenceNumber();
        // 2
        generator.nextSequenceNumber();
        // Create a brand‑new instance and verify it starts at 1.
        BasicSequenceNumberGenerator fresh = new BasicSequenceNumberGenerator();
        assertEquals(1L, fresh.nextSequenceNumber(), "A newly created generator must start its sequence at 1");
    }

    @Test
    @DisplayName("Multiple instances maintain independent counters")
    void multipleInstancesIndependence() {
        BasicSequenceNumberGenerator genA = new BasicSequenceNumberGenerator();
        BasicSequenceNumberGenerator genB = new BasicSequenceNumberGenerator();
        // First call on each instance should return 1 independently.
        assertAll(() -> assertEquals(1L, genA.nextSequenceNumber(), "First call on generator A should be 1"), () -> assertEquals(1L, genB.nextSequenceNumber(), "First call on generator B should also be 1"));
        // Subsequent calls continue independently.
        assertAll(() -> assertEquals(2L, genA.nextSequenceNumber(), "Second call on generator A should be 2"), () -> assertEquals(2L, genB.nextSequenceNumber(), "Second call on generator B should be 2"));
    }

    @Test
    @DisplayName("Large sequential count – tenth call returns 10")
    void largeSequentialCount() {
        long result = 0L;
        for (int i = 0; i < 10; i++) {
            result = generator.nextSequenceNumber();
        }
        assertEquals(10L, result, "After ten invocations the returned value should be 10");
    }

    @Test
    @DisplayName("Overflow handling – wrap from Long.MAX_VALUE to Long.MIN_VALUE")
    void overflowHandling() throws Exception {
        // Use reflection to set the private AtomicLong field to Long.MAX_VALUE.
        Field atomicLongField = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        atomicLongField.setAccessible(true);
        java.util.concurrent.atomic.AtomicLong atomicLong = (java.util.concurrent.atomic.AtomicLong) atomicLongField.get(generator);
        atomicLong.set(Long.MAX_VALUE);
        // The next call should overflow to Long.MIN_VALUE.
        long overflowValue = generator.nextSequenceNumber();
        assertEquals(Long.MIN_VALUE, overflowValue, "Overflow should produce Long.MIN_VALUE");
        // The following call should continue incrementing from Long.MIN_VALUE.
        long nextValue = generator.nextSequenceNumber();
        assertEquals(Long.MIN_VALUE + 1, nextValue, "Value after overflow should be Long.MIN_VALUE + 1");
    }
}
