package ch.qos.logback.core;

import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class ContextBase_setSequenceNumberGenerator_Test {

    private ContextBase context;

    /**
     * Minimal {@link SequenceNumberGenerator} implementation used in the tests.
     * It does nothing besides returning a constant sequence number and providing
     * a no‑op {@code addError} implementation required by {@link ContextAware}.
     */
//     private static class SimpleSequenceNumberGenerator implements SequenceNumberGenerator {

        @Override
        public long nextSequenceNumber() {
            return 0L;
        }

        // Required by ContextAware – single‑argument version.
        @Override
        public void addError(String msg) {
            // no‑op
        }

        // Optional two‑argument version (kept for completeness).
        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }

    /**
     * A generator that returns an incrementing long starting at 1.
     * It also supplies the mandatory {@code addError} method.
     */
//     private static class IncrementingSequenceNumberGenerator implements SequenceNumberGenerator {

        private long counter = 0L;

        /**
         * Returns the next value in the sequence.
         *
         * @return next long value (starting at 1)
         */
        public long next() {
            return nextSequenceNumber();
        }

        @Override
        public long nextSequenceNumber() {
            return ++counter;
        }

        // Required by ContextAware – single‑argument version.
        @Override
        public void addError(String msg) {
            // no‑op
        }

        // Optional two‑argument version (kept for completeness).
        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it only initialises internal maps and collision maps.
        context = new ContextBase();
    }

    @Test
    void setSequenceNumberGenerator_assignsGenerator(@Mock SequenceNumberGenerator generator) {
        // GIVEN a fresh ContextBase instance and a mocked SequenceNumberGenerator
        // WHEN the generator is set
        context.setSequenceNumberGenerator(generator);
        // THEN the same instance should be returned by the getter
        assertSame(generator, context.getSequenceNumberGenerator(), "The getter should return the exact instance that was set.");
    }

//     @Test
//     void setSequenceNumberGenerator_allowsNull() {
//         // GIVEN a ContextBase with a previously set generator
//         SequenceNumberGenerator first = new SequenceNumberGenerator() {
// 
//             @Override
//             public long nextSequenceNumber() {
//                 return 0L;
//             }
// 
//             // Required by ContextAware – single‑argument version.
//             @Override
//             public void addError(String msg) {
//                 // no‑op
//             }
// 
//             // Optional two‑argument version (kept for completeness).
//             @Override
//             public void addError(String msg, Throwable ex) {
//                 // no‑op
//             }
//         };
//         context.setSequenceNumberGenerator(first);
//         assertNotNull(context.getSequenceNumberGenerator(), "Pre‑condition: generator should be set.");
//         // WHEN the generator is cleared by passing null
//         context.setSequenceNumberGenerator(null);
//         // THEN the getter must return null
//         assertNull(context.getSequenceNumberGenerator(), "The getter should return null after the generator has been cleared.");
//     }

    @Test
    void setSequenceNumberGenerator_overwritesPrevious(@Mock SequenceNumberGenerator first, @Mock SequenceNumberGenerator second) {
        // GIVEN a ContextBase with an initial generator
        context.setSequenceNumberGenerator(first);
        assertSame(first, context.getSequenceNumberGenerator(), "Initial generator should be stored.");
        // WHEN a different generator is set
        context.setSequenceNumberGenerator(second);
        // THEN the new generator replaces the old one
        assertSame(second, context.getSequenceNumberGenerator(), "The new generator should overwrite the previous one.");
        assertNotSame(first, context.getSequenceNumberGenerator(), "The previous generator should no longer be returned.");
    }

    @Test
    void setSequenceNumberGenerator_idempotentSet() {
        // GIVEN a freshly created generator
        SimpleSequenceNumberGenerator generator = new SimpleSequenceNumberGenerator();
        // WHEN the same instance is set twice
        context.setSequenceNumberGenerator(generator);
        context.setSequenceNumberGenerator(generator);
        // THEN the getter still returns that exact instance
        assertSame(generator, context.getSequenceNumberGenerator(), "Repeated setting of the same instance must not change the stored reference.");
    }

    @Test
    void setSequenceNumberGenerator_customImplementationBehavior() {
        // GIVEN a generator that produces an incrementing sequence
        IncrementingSequenceNumberGenerator generator = new IncrementingSequenceNumberGenerator();
        // WHEN it is stored in the context
        context.setSequenceNumberGenerator(generator);
        // THEN the same instance is returned
        SequenceNumberGenerator retrieved = context.getSequenceNumberGenerator();
        assertSame(generator, retrieved, "Getter must return the exact custom generator instance.");
        // AND invoking its behaviour works as expected
        assertEquals(1L, ((IncrementingSequenceNumberGenerator) retrieved).next(), "First call to next() should return 1");
        assertEquals(2L, ((IncrementingSequenceNumberGenerator) retrieved).next(), "Second call to next() should return 2");
    }

    @Test
    void setSequenceNumberGenerator_nullAfterNonNull() {
        // GIVEN a non‑null generator previously stored
        SimpleSequenceNumberGenerator initial = new SimpleSequenceNumberGenerator();
        context.setSequenceNumberGenerator(initial);
        assertNotNull(context.getSequenceNumberGenerator(), "Pre‑condition: generator should be set.");
        // WHEN null is set afterwards
        context.setSequenceNumberGenerator(null);
        // THEN the getter returns null
        assertNull(context.getSequenceNumberGenerator(), "After clearing, getter must return null.");
    }

    @Test
    void setSequenceNumberGenerator_concurrentSets() throws Exception {
        // GIVEN two distinct generators
        SimpleSequenceNumberGenerator generatorA = new SimpleSequenceNumberGenerator();
        SimpleSequenceNumberGenerator generatorB = new SimpleSequenceNumberGenerator();
        // Use an ExecutorService to run two tasks concurrently
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        Runnable taskA = () -> {
            try {
                // ensure both threads start at the same time
                startLatch.await();
                context.setSequenceNumberGenerator(generatorA);
            } catch (InterruptedException ignored) {
            }
        };
        Runnable taskB = () -> {
            try {
                startLatch.await();
                context.setSequenceNumberGenerator(generatorB);
            } catch (InterruptedException ignored) {
            }
        };
        Future<?> fA = executor.submit(taskA);
        Future<?> fB = executor.submit(taskB);
        // Release both threads
        startLatch.countDown();
        // Wait for completion (any exception will be re‑thrown)
        fA.get();
        fB.get();
        executor.shutdownNow();
        // THEN no exception was thrown and the stored generator is one of the two
        SequenceNumberGenerator stored = context.getSequenceNumberGenerator();
        assertTrue(stored == generatorA || stored == generatorB, "After concurrent sets, the stored generator should be either A or B (last write wins).");
    }
}