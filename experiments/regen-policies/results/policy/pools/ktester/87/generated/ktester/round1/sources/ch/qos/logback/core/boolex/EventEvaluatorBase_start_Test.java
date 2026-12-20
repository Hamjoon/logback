import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class EventEvaluatorBase_start_Test {

    /**
     * Instance of a concrete {@code EventEvaluatorBase} used in the tests.
     */
//     private EventEvaluatorBase<Object> evaluator;

//     class CounterEvaluator extends EventEvaluatorBase<Object> {

        int counter = 0;

//         @Override
//         public boolean evaluate(Object event) {
//             return false;
//         }

//         @Override
//         public void start() {
//             // subclass‑specific side effect
//             counter++;
//             // invoke base implementation
//             super.start();
//         }
    }

//     class NoSuperStartEvaluator extends EventEvaluatorBase<Object> {

//         @Override
//         public boolean evaluate(Object event) {
//             return false;
//         }

//         @Override
//         public void start() {
//             // deliberately NOT calling super.start()
//             // no side‑effects
//         }
    }

//     class CounterEvaluator extends EventEvaluatorBase<Object> {

        int counter = 0;

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void start() {
            // subclass‑specific side effect
            counter++;
            // invoke base implementation
            super.start();
        }
    }

//     class NoSuperStartEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void start() {
            // deliberately NOT calling super.start()
            // no side‑effects
        }
    }

//     class CounterEvaluator extends EventEvaluatorBase<Object> {

        int counter = 0;

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void start() {
            // subclass‑specific side effect
            counter++;
            // invoke base implementation
            super.start();
        }
    }

//     class NoSuperStartEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void start() {
            // deliberately NOT calling super.start()
            // no side‑effects
        }
    }

    // no side‑effects
    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass. The {@code evaluate} method is
        // irrelevant for the {@code start()} behaviour we are testing.
//         evaluator = new EventEvaluatorBase<Object>() {

//             @Override
            public boolean evaluate(Object event) {
                return false;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the garbage collector.
        evaluator = null;
    }

    @Test
    void start_shouldSetStartedFlagToTrue() {
        // Given: a freshly created evaluator (started flag defaults to false)
        assertFalse(evaluator.isStarted(), "Evaluator should not be started before calling start()");
        // When: start() is invoked
        evaluator.start();
        // Then: the started flag must be true
        assertTrue(evaluator.isStarted(), "Evaluator should be marked as started after calling start()");
    }

    @Test
    void start_isIdempotent() {
        // Given: evaluator already started
        evaluator.start();
        assertTrue(evaluator.isStarted(), "Pre‑condition failed – evaluator should be started");
        // When: start() is called again
        evaluator.start();
        // Then: the started flag remains true (no side‑effects)
        assertTrue(evaluator.isStarted(), "Evaluator should remain started after a second start() call");
    }

    @Test
    void start_doesNotAlterNameField() {
        // Given: a name is set
        String originalName = "myEvaluator";
        evaluator.setName(originalName);
        assertEquals(originalName, evaluator.getName(), "Pre‑condition failed – name should be set correctly");
        // When: start() is invoked
        evaluator.start();
        // Then: name remains unchanged
        assertEquals(originalName, evaluator.getName(), "The name field must not be modified by start()");
    }

    @Test
    void start_withNullName_doesNotThrowException_andKeepsNameNull() {
        // Given: name explicitly set to null
        evaluator.setName(null);
        assertNull(evaluator.getName(), "Pre‑condition failed – name should be null");
        // When/Then: start() should not throw and name stays null
        assertDoesNotThrow((Executable) evaluator::start, "Calling start() with a null name must not throw");
        assertTrue(evaluator.isStarted(), "Evaluator should be started");
        assertNull(evaluator.getName(), "Name should remain null after start()");
    }

    @Test
    void start_neverThrowsException() {
        // Simple guard test – ensures start() never throws any RuntimeException
        assertDoesNotThrow((Executable) evaluator::start, "Calling start() must not throw any exception");
    }

    @Test
    void start_concurrentInvocationsResultInStartedTrue() throws InterruptedException, ExecutionException {
        // Given: a thread pool that will call start() many times concurrently
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                evaluator.start();
                return null;
            });
        }
        // When: all tasks are executed
        List<Future<Void>> futures = executor.invokeAll(tasks);
        // Ensure no task threw an exception
        for (Future<Void> f : futures) {
            // re‑throws any exception
            f.get();
        }
        executor.shutdownNow();
        // Then: the started flag must be true and no exception was observed
        assertTrue(evaluator.isStarted(), "After concurrent start() calls the evaluator must be started");
    }

    @Test
    void start_concurrentInvocationsDoNotThrow() throws InterruptedException {
        // Given: many threads invoking start()
        int threadCount = 30;
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Throwable> errors = new CopyOnWriteArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    evaluator.start();
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    latch.countDown();
                }
            });
        }
        // When: wait for all threads to finish
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // Then: no exception should have been captured
        assertTrue(errors.isEmpty(), "Concurrent start() calls must not produce any exception, but got: " + errors);
    }

    @Test
    void start_afterStop_resetsStartedFlag() {
        // Given: evaluator is started then stopped
        evaluator.start();
        assertTrue(evaluator.isStarted(), "Pre‑condition: evaluator should be started");
        // expected to reset started to false
        evaluator.stop();
        assertFalse(evaluator.isStarted(), "After stop() the evaluator should not be started");
        // When: start() is called again
        evaluator.start();
        // Then: started must be true again
        assertTrue(evaluator.isStarted(), "Evaluator should be started again after calling start() following a stop()");
    }

    @Test
    void start_afterStop_doesNotChangeName() {
        // Given: a name is set, then stop() is called
        String name = "persistentName";
        evaluator.setName(name);
        evaluator.start();
        evaluator.stop();
        // When: start() is invoked again
        evaluator.start();
        // Then: name must remain unchanged
        assertEquals(name, evaluator.getName(), "The name field must stay unchanged after stop() and subsequent start()");
    }

//     @Test
//     void subclass_overridingStart_callsSuperAndHasSideEffect() {
//         // Counter to verify subclass side‑effect
//         class CounterEvaluator extends EventEvaluatorBase<Object> {
// 
//             int counter = 0;
// 
//             @Override
//             public boolean evaluate(Object event) {
//                 return false;
//             }
// 
//             @Override
//             public void start() {
//                 // subclass‑specific side effect
//                 counter++;
//                 // invoke base implementation
//                 super.start();
//             }
//         }
//         CounterEvaluator sub = new CounterEvaluator();
//         assertFalse(sub.isStarted(), "Pre‑condition: not started");
//         assertEquals(0, sub.counter, "Pre‑condition: counter should be zero");
//         sub.start();
//         assertTrue(sub.isStarted(), "Base started flag must be true after super.start()");
//         assertEquals(1, sub.counter, "Subclass counter must have been incremented exactly once");
//     }

//     @Test
//     void subclass_overridingStart_withoutCallingSuper_doesNotThrow() {
//         class NoSuperStartEvaluator extends EventEvaluatorBase<Object> {
// 
//             @Override
//             public boolean evaluate(Object event) {
//                 return false;
//             }
// 
//             @Override
//             public void start() {
//                 // deliberately NOT calling super.start()
//                 // no side‑effects
//             }
//         }
//         NoSuperStartEvaluator sub = new NoSuperStartEvaluator();
//         // The overridden start() should not throw any exception
//         assertDoesNotThrow((Executable) sub::start, "Overriding start() without super.start() must not throw");
//         // Since super.start() wasn't called, the base flag stays false
//         assertFalse(sub.isStarted(), "Base started flag remains false when subclass does not invoke super.start()");
//     }
}