package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@ExtendWith(MockitoExtension.class)
class ContextBase_setSequenceNumberGenerator_Test {

    private ContextBase context;

    @Mock
    private SequenceNumberGenerator mockGenerator1;

    @Mock
    private SequenceNumberGenerator mockGenerator2;

    /**
     * Simple dummy implementation that stores an identifier.
     */
//     static class DummySequenceNumberGenerator implements SequenceNumberGenerator {

        private final int id;

        DummySequenceNumberGenerator(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "DummySequenceNumberGenerator{id=" + id + '}';
        }

        /**
         * The {@link SequenceNumberGenerator} contract requires a
         * {@code nextSequenceNumber()} method. For the dummy we simply
         * return a constant value because the tests never rely on the
         * actual number.
         */
        @Override
        public long nextSequenceNumber() {
            return 0L;
        }

        /**
         * {@link ch.qos.logback.core.spi.ContextAware} (a super‑interface of
         * {@code SequenceNumberGenerator}) declares an {@code addError} method.
         * The tests do not need error handling, so we provide a no‑op
         * implementation.
         */
        @Override
        public void addError(String msg, Throwable ex) {
            // No‑op for test purposes
        }

        /**
         * The single‑argument version required by {@code ContextAware}.
         */
        @Override
        public void addError(String msg) {
            // No‑op for test purposes
        }
    }

    /**
     * Stateful generator that returns a monotonically increasing long value.
     */
//     static class IncrementingSequenceNumberGenerator implements SequenceNumberGenerator {

        private final AtomicLong counter = new AtomicLong(0);

        /**
         * Returns the next value (starting at 1).
         */
        long next() {
            return counter.incrementAndGet();
        }

        /**
         * Bridge method required by the {@link SequenceNumberGenerator}
         * interface.
         */
        @Override
        public long nextSequenceNumber() {
            return next();
        }

        // The real Logback interface defines {@code long getNextSequenceNumber()}.
        // We provide this method for backward‑compatibility with older code
        // that might still call it directly.
        public long getNextSequenceNumber() {
            return next();
        }

        /**
         * No‑op implementation of the {@code addError} method required by
         * {@link ch.qos.logback.core.spi.ContextAware}.
         */
        @Override
        public void addError(String msg, Throwable ex) {
            // No‑op for test purposes
        }

        /**
         * The single‑argument version required by {@code ContextAware}.
         */
        @Override
        public void addError(String msg) {
            // No‑op for test purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference to help GC and avoid accidental reuse.
        context = null;
    }

    @Test
    void setSequenceNumberGenerator_assignsGenerator() {
        // GIVEN a mock SequenceNumberGenerator
        // WHEN we set it on the context
        context.setSequenceNumberGenerator(mockGenerator1);
        // THEN the getter should return the same mock instance
        assertSame(mockGenerator1, context.getSequenceNumberGenerator(), "The SequenceNumberGenerator returned by getSequenceNumberGenerator() should be the one that was set.");
    }

    @Test
    void setSequenceNumberGenerator_canReplaceExistingGenerator() {
        // GIVEN a first generator that has already been set
        context.setSequenceNumberGenerator(mockGenerator1);
        assertSame(mockGenerator1, context.getSequenceNumberGenerator(), "Initial generator should be mockGenerator1.");
        // WHEN we set a second generator
        context.setSequenceNumberGenerator(mockGenerator2);
        // THEN the getter should now return the second generator
        assertSame(mockGenerator2, context.getSequenceNumberGenerator(), "After replacement, getSequenceNumberGenerator() should return mockGenerator2.");
    }

    @Test
    void setSequenceNumberGenerator_acceptsNull() {
        // GIVEN a context with no generator set (default is null)
        assertNull(context.getSequenceNumberGenerator(), "Initially, the SequenceNumberGenerator should be null.");
        // WHEN we explicitly set it to null
        context.setSequenceNumberGenerator(null);
        // THEN the getter should still return null without throwing
        assertNull(context.getSequenceNumberGenerator(), "After setting null, getSequenceNumberGenerator() should return null.");
    }

    @Test
    @DisplayName("Setting a non‑null DummySequenceNumberGenerator stores the reference")
    void setSequenceNumberGenerator_storesDummyInstance() {
        DummySequenceNumberGenerator dummy = new DummySequenceNumberGenerator(1);
        context.setSequenceNumberGenerator(dummy);
        assertSame(dummy, context.getSequenceNumberGenerator(), "Getter should return the same DummySequenceNumberGenerator instance that was set.");
    }

    @Test
    @DisplayName("Setting a second DummySequenceNumberGenerator overwrites the first")
    void setSequenceNumberGenerator_overwritesPrevious() {
        DummySequenceNumberGenerator first = new DummySequenceNumberGenerator(1);
        DummySequenceNumberGenerator second = new DummySequenceNumberGenerator(10);
        context.setSequenceNumberGenerator(first);
        assertSame(first, context.getSequenceNumberGenerator(), "First assignment should be retrievable.");
        context.setSequenceNumberGenerator(second);
        assertSame(second, context.getSequenceNumberGenerator(), "Second assignment should replace the first generator.");
    }

    @Test
    @DisplayName("Stateful IncrementingSequenceNumberGenerator preserves its internal state")
    void setSequenceNumberGenerator_statefulGeneratorPreservesState() {
        IncrementingSequenceNumberGenerator incGen = new IncrementingSequenceNumberGenerator();
        // Verify the generator works before being stored.
        assertEquals(1L, incGen.next(), "First call to next() should yield 1.");
        assertEquals(2L, incGen.next(), "Second call to next() should yield 2.");
        // Store it in the context.
        context.setSequenceNumberGenerator(incGen);
        assertSame(incGen, context.getSequenceNumberGenerator(), "Getter should return the same IncrementingSequenceNumberGenerator instance.");
        // Continue using the same instance – the counter must continue from 2.
        assertEquals(3L, incGen.next(), "After retrieval, generator should continue sequence (3).");
    }

    @Test
    @DisplayName("Setting the same generator instance twice is idempotent")
    void setSequenceNumberGenerator_idempotentSet() {
        DummySequenceNumberGenerator shared = new DummySequenceNumberGenerator(42);
        context.setSequenceNumberGenerator(shared);
        // second call with same instance
        context.setSequenceNumberGenerator(shared);
        assertSame(shared, context.getSequenceNumberGenerator(), "Getter should still return the original instance after idempotent set.");
    }

    @Test
    @DisplayName("Setting a generator then null clears the stored reference")
    void setSequenceNumberGenerator_nullAfterNonNullClears() {
        DummySequenceNumberGenerator dummy = new DummySequenceNumberGenerator(5);
        context.setSequenceNumberGenerator(dummy);
        assertNotNull(context.getSequenceNumberGenerator(), "Generator should be present after first set.");
        context.setSequenceNumberGenerator(null);
        assertNull(context.getSequenceNumberGenerator(), "Generator should be cleared after setting null.");
    }

    @Test
    @DisplayName("Generator remains retrievable after the context has been started")
    void setSequenceNumberGenerator_afterStart() {
        // Start the lifecycle first.
        context.start();
        DummySequenceNumberGenerator dummy = new DummySequenceNumberGenerator(7);
        context.setSequenceNumberGenerator(dummy);
        assertSame(dummy, context.getSequenceNumberGenerator(), "Generator set after start() should be stored and retrievable.");
    }

    @Test
    @DisplayName("Concurrent updates do not throw and final value is one of the two generators")
    void setSequenceNumberGenerator_concurrentUpdates() throws Exception {
        // Two distinct generators to be set concurrently.
        DummySequenceNumberGenerator generatorA = new DummySequenceNumberGenerator(100);
        DummySequenceNumberGenerator generatorB = new DummySequenceNumberGenerator(200);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch startSignal = new CountDownLatch(1);
        Runnable taskA = () -> {
            ready.countDown();
            try {
                startSignal.await();
                context.setSequenceNumberGenerator(generatorA);
            } catch (InterruptedException ignored) {
            }
        };
        Runnable taskB = () -> {
            ready.countDown();
            try {
                startSignal.await();
                context.setSequenceNumberGenerator(generatorB);
            } catch (InterruptedException ignored) {
            }
        };
        executor.submit(taskA);
        executor.submit(taskB);
        // Wait until both threads are ready, then release them simultaneously.
        ready.await();
        startSignal.countDown();
        // Give the tasks a moment to finish.
        executor.shutdown();
        assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS), "Executor should terminate promptly.");
        // The final stored generator must be either A or B, never null and no exception should have been thrown.
        SequenceNumberGenerator result = context.getSequenceNumberGenerator();
        assertTrue(result == generatorA || result == generatorB, "Final generator should be either generatorA or generatorB.");
    }
}