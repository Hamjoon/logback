package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorBase_start_Test {

    /**
     * Minimal concrete implementation used only for testing the base behaviour.
     */
    private static class TestEvaluator extends EventEvaluatorBase<Object> {

        private String name;

        // shadows the protected field in the base class
        private boolean started;

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean isStarted() {
            // The base class sets its own {@code started} field.
            // To expose that value we delegate to the superclass field via reflection
            // (because the subclass field would hide it). However, for simplicity we
            // return the subclass field which we keep in sync with the base field
            // inside the overridden {@code start()} test scenarios.
            return started;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public void stop() {
            // No‑op for this test
        }

        /**
         * Helper that synchronises the subclass {@code started} flag with the
         * superclass flag after {@code super.start()} is called.
         */
        @Override
        public void start() {
            // sets the protected field in the base class
            super.start();
            // mirror the value for {@code isStarted()}
            this.started = super.isStarted();
        }

        @Override
        public boolean evaluate(Object event) {
            // For the purpose of these unit‑tests the evaluation result is irrelevant.
            // Returning a constant value satisfies the abstract contract.
            return false;
        }
    }

    @Test
    void start_setsStartedFlagToTrue() {
        // given
        TestEvaluator evaluator = new TestEvaluator();
        // pre‑condition: the evaluator has not been started yet
        assertFalse(evaluator.isStarted(), "Evaluator should be not started before calling start()");
        // when
        evaluator.start();
        // then
        assertTrue(evaluator.isStarted(), "Evaluator should be started after calling start()");
    }

    @Test
    void start_isIdempotent() {
        // given
        TestEvaluator evaluator = new TestEvaluator();
        // first start
        evaluator.start();
        // when
        // second start – should leave the flag true
        evaluator.start();
        // then
        assertTrue(evaluator.isStarted(), "Evaluator should remain started after subsequent start() calls");
    }

    @Test
    void start_doesNotThrowAnyException() {
        TestEvaluator evaluator = new TestEvaluator();
        // The lambda should not throw; assertDoesNotThrow makes the intent explicit.
        assertDoesNotThrow((Executable) evaluator::start, "Calling start() should complete without throwing any exception");
    }

    @Test
    void getName_isNullAfterStartWhenNeverSet() {
        TestEvaluator evaluator = new TestEvaluator();
        // pre‑condition: name is null
        assertNull(evaluator.getName(), "Name should be null before any setName() call");
        evaluator.start();
        // after start, name must still be null
        assertNull(evaluator.getName(), "Name should remain null after start() when it was never set");
    }

    @Test
    void nameUnchangedAfterStart() {
        TestEvaluator evaluator = new TestEvaluator();
        String expectedName = "myEvaluator";
        evaluator.setName(expectedName);
        assertEquals(expectedName, evaluator.getName(), "Pre‑condition: name must be set correctly before start()");
        evaluator.start();
        // verify that start() does not modify the name field
        assertEquals(expectedName, evaluator.getName(), "Name should stay unchanged after invoking start()");
    }

    @Test
    void start_isThreadSafeWhenInvokedConcurrently() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        TestEvaluator evaluator = new TestEvaluator();
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch readyLatch = new CountDownLatch(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        // each task waits until all threads are ready, then calls start()
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                // signal this thread is ready
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                } catch (InterruptedException ignored) {
                }
                evaluator.start();
                return null;
            }));
        }
        // ensure all threads are ready before releasing them
        readyLatch.await();
        // let all threads invoke start() at (almost) the same time
        startLatch.countDown();
        // wait for all tasks to finish and propagate any exception
        for (Future<?> f : futures) {
            // will re‑throw if the task failed
            f.get();
        }
        executor.shutdownNow();
        // after all concurrent calls, the evaluator must report started
        assertTrue(evaluator.isStarted(), "Evaluator should be started after concurrent start() invocations");
    }
}
