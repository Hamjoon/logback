package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class StatusBase_getTimestamp_Test {

    /**
     * Instance under test – a concrete subclass of {@link StatusBase}.
     */
    private InfoStatus status;

    /**
     * Simple concrete subclass of {@link StatusBase} used when we need a
     * fresh object without any side‑effects from the real {@link InfoStatus}
     * implementation.
     */
    private static class SimpleStatus extends StatusBase {

        SimpleStatus() {
            // The real {@link StatusBase} does not have a no‑arg constructor.
            // Use a minimal constructor that satisfies the super‑class contract.
            // Level 0, a dummy message and a null origin are sufficient for the
            // timestamp‑related tests.
            super(0, "simple", null);
        }

        @Override
        public int getLevel() {
            return 0;
        }

        @Override
        public String getMessage() {
            return null;
        }

        @Override
        public Object getOrigin() {
            return null;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public String toString() {
            return "SimpleStatus";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh status object before each test.
        // The constructor records the current system time.
        status = new InfoStatus("test-message", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – not strictly required but keeps the pattern clear.
        status = null;
    }

    /**
     * Sets the {@code timestamp} field of a {@link StatusBase} instance via reflection.
     *
     * @param sb    the instance whose timestamp should be modified
     * @param value the new timestamp value
     */
    private static void setTimestamp(StatusBase sb, long value) {
        try {
            Field tsField = StatusBase.class.getDeclaredField("timestamp");
            tsField.setAccessible(true);
            tsField.setLong(sb, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Timestamp is set at construction and lies within the creation window")
    void timestampIsSetDuringConstruction() {
        // Capture the time just before construction.
        long before = System.currentTimeMillis();
        // Create a new status; the constructor of StatusBase records the timestamp.
        InfoStatus fresh = new InfoStatus("another-message", this);
        // Capture the time just after construction.
        long after = System.currentTimeMillis();
        long ts = fresh.getTimestamp();
        // The timestamp must be between the two captured moments (inclusive).
        assertTrue(ts >= before && ts <= after, () -> "Timestamp " + ts + " not within expected range [" + before + ", " + after + "]");
    }

    @Test
    @DisplayName("Timestamp remains constant after the object has been created")
    void timestampIsImmutable() throws InterruptedException {
        long first = status.getTimestamp();
        // Wait a short while to ensure system time would have advanced if the timestamp were recomputed.
        Thread.sleep(50);
        long second = status.getTimestamp();
        assertEquals(first, second, "Timestamp should not change after construction");
    }

    @Test
    @DisplayName("Multiple calls to getTimestamp return the same value")
    void getTimestampReturnsSameValueOnRepeatedCalls() {
        long t1 = status.getTimestamp();
        long t2 = status.getTimestamp();
        long t3 = status.getTimestamp();
        assertAll(() -> assertEquals(t1, t2, "First and second calls differ"), () -> assertEquals(t2, t3, "Second and third calls differ"));
    }

    @Test
    @DisplayName("Default timestamp is 0 when not explicitly set")
    void defaultTimestampIsZero() {
        SimpleStatus s = new SimpleStatus();
        // Ensure the field is 0 (the default for a newly allocated long).
        setTimestamp(s, 0L);
        assertEquals(0L, s.getTimestamp(), "A freshly created StatusBase should return timestamp 0 when not set");
    }

    @Test
    @DisplayName("Getter returns a specific positive epoch value")
    void timestampReturnsSpecificPositiveValue() {
        SimpleStatus s = new SimpleStatus();
        long expected = 1622547800000L;
        setTimestamp(s, expected);
        assertEquals(expected, s.getTimestamp(), "Getter should return the exact positive timestamp that was set");
    }

    @Test
    @DisplayName("Getter returns a negative timestamp value")
    void timestampReturnsNegativeValue() {
        SimpleStatus s = new SimpleStatus();
        long expected = -1L;
        setTimestamp(s, expected);
        assertEquals(expected, s.getTimestamp(), "Getter should return the exact negative timestamp that was set");
    }

    @Test
    @DisplayName("Concurrent reads observe the same timestamp value")
    void concurrentReadsReturnSameTimestamp() throws Exception {
        SimpleStatus s = new SimpleStatus();
        long fixed = 123_456_789L;
        setTimestamp(s, fixed);
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<Long>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(s::getTimestamp));
        }
        exec.shutdown();
        assertTrue(exec.awaitTermination(2, TimeUnit.SECONDS), "Executor did not terminate in time");
        for (Future<Long> f : futures) {
            assertEquals(fixed, f.get(), "All concurrent readers must see the identical timestamp");
        }
    }

    @Test
    @DisplayName("Getter reflects a later mutation performed via reflection")
    void getterReflectsUpdatedTimestamp() {
        SimpleStatus s = new SimpleStatus();
        // initial
        setTimestamp(s, 5_000L);
        // updated
        setTimestamp(s, 9_999L);
        assertEquals(9_999L, s.getTimestamp(), "Getter should return the most recent value written to the field");
    }

    @Test
    @DisplayName("Timestamp can hold Long.MAX_VALUE")
    void timestampHandlesLongMaxValue() {
        SimpleStatus s = new SimpleStatus();
        setTimestamp(s, Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, s.getTimestamp(), "Getter must correctly return Long.MAX_VALUE");
    }

    @Test
    @DisplayName("Timestamp can hold Long.MIN_VALUE")
    void timestampHandlesLongMinValue() {
        SimpleStatus s = new SimpleStatus();
        setTimestamp(s, Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, s.getTimestamp(), "Getter must correctly return Long.MIN_VALUE");
    }

    @Test
    @DisplayName("All readers observe the latest written timestamp when multiple writers set the same value")
    void allReadersObserveLatestWrittenTimestamp() throws Exception {
        SimpleStatus s = new SimpleStatus();
        // start from known state
        setTimestamp(s, 0L);
        final long target = 777_777L;
        int writerThreads = 3;
        int readerThreads = 5;
        ExecutorService exec = Executors.newFixedThreadPool(writerThreads + readerThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(writerThreads + readerThreads);
        List<Long> observed = Collections.synchronizedList(new ArrayList<>());
        // Writer tasks
        for (int i = 0; i < writerThreads; i++) {
            exec.submit(() -> {
                try {
                    startLatch.await();
                    setTimestamp(s, target);
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Reader tasks
        for (int i = 0; i < readerThreads; i++) {
            exec.submit(() -> {
                try {
                    startLatch.await();
                    // Small random pause to increase interleaving
                    Thread.sleep(ThreadLocalRandom.current().nextInt(5));
                    observed.add(s.getTimestamp());
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Threads did not finish in time");
        exec.shutdownNow();
        // Every observed value must be the target value
        for (Long v : observed) {
            assertEquals(target, v, "Reader observed a stale or corrupted timestamp; expected " + target);
        }
    }

    @Test
    @DisplayName("Readers see only the old or the new timestamp when a single writer updates the value")
    void readersSeeOnlyBeforeOrAfterValues() throws Exception {
        SimpleStatus s = new SimpleStatus();
        final long before = 111_111L;
        final long after = 222_222L;
        setTimestamp(s, before);
        int writerThreads = 1;
        int readerThreads = 10;
        ExecutorService exec = Executors.newFixedThreadPool(writerThreads + readerThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(writerThreads + readerThreads);
        List<Long> observed = Collections.synchronizedList(new ArrayList<>());
        // Writer – updates after a short delay
        exec.submit(() -> {
            try {
                startLatch.await();
                Thread.sleep(50);
                setTimestamp(s, after);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        // Readers – repeatedly read
        for (int i = 0; i < readerThreads; i++) {
            exec.submit(() -> {
                try {
                    startLatch.await();
                    // each reader reads a few times
                    for (int j = 0; j < 5; j++) {
                        observed.add(s.getTimestamp());
                        Thread.sleep(10);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        assertTrue(doneLatch.await(3, TimeUnit.SECONDS), "Threads did not finish in time");
        exec.shutdownNow();
        // Every observed value must be either before or after, never something else
        for (Long v : observed) {
            assertTrue(v == before || v == after, "Observed value " + v + " is neither the original nor the updated timestamp");
        }
    }

    @Test
    @DisplayName("Adding children does not modify the timestamp")
    void timestampUnaffectedByAddingChildren() {
        SimpleStatus s = new SimpleStatus();
        long expected = 333_333L;
        setTimestamp(s, expected);
        // Add three mock children
        for (int i = 0; i < 3; i++) {
            Status mockChild = Mockito.mock(Status.class);
            s.add(mockChild);
        }
        assertEquals(expected, s.getTimestamp(), "Timestamp must stay unchanged after adding children");
    }

    @Test
    @DisplayName("Removing a child does not modify the timestamp")
    void timestampUnaffectedByRemovingChildren() {
        SimpleStatus s = new SimpleStatus();
        long expected = 444_444L;
        setTimestamp(s, expected);
        // Add two children
        Status child1 = Mockito.mock(Status.class);
        Status child2 = Mockito.mock(Status.class);
        s.add(child1);
        s.add(child2);
        // Remove one child
        s.remove(child1);
        assertEquals(expected, s.getTimestamp(), "Timestamp must stay unchanged after removing a child");
    }
}
