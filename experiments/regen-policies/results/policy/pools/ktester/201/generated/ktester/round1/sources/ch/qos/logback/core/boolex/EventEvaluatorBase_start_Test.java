package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorBase_start_Test {

    /**
     * Instance of a concrete subclass of {@link EventEvaluatorBase} used in the tests.
     */
    private EventEvaluatorBase<Object> evaluator;

    @BeforeEach
    void setupBeforeEach() {
        // Minimal concrete implementation that also provides a sensible stop()
        // implementation and a dummy evaluate() implementation.
        evaluator = new EventEvaluatorBase<Object>() {

            @Override
            public boolean evaluate(Object event) {
                // For the purpose of these tests the evaluation result is irrelevant.
                return false;
            }

            @Override
            public void stop() {
                // Mimic the expected contract: stop() resets the started flag.
                this.started = false;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary.
        evaluator = null;
    }

    @Test
    @DisplayName("start() should set the started flag to true")
    void testStartSetsStartedTrue() {
        // Given: a freshly created evaluator (started flag should be false)
        assertFalse(evaluator.isStarted(), "Evaluator should not be started before start() is called");
        // When: start() is invoked
        evaluator.start();
        // Then: the started flag must be true
        assertTrue(evaluator.isStarted(), "Evaluator should be started after start() is called");
    }

    /**
     * Verify that a newly created evaluator reports not started.
     */
    @Test
    @DisplayName("Initial state: isStarted() returns false before start()")
    void testInitialNotStarted() {
        assertFalse(evaluator.isStarted(), "Evaluator should not be started before start() is called");
    }

    /**
     * Verify idempotent behaviour – multiple start() calls keep the evaluator started.
     */
    @ParameterizedTest(name = "start() called {0} times")
    @ValueSource(ints = { 2, 3, 5 })
    @DisplayName("start() is idempotent")
    void testStartIdempotent(int repetitions) {
        for (int i = 0; i < repetitions; i++) {
            evaluator.start();
        }
        assertTrue(evaluator.isStarted(), "Evaluator should remain started after multiple start() invocations");
    }

    /**
     * Ensure that start() does not modify the name property.
     */
    @Test
    @DisplayName("getName() unchanged by start()")
    void testNameUnchangedByStart() {
        String expectedName = "myEvaluator";
        evaluator.setName(expectedName);
        // sanity check before start()
        assertEquals(expectedName, evaluator.getName(), "Name should be set correctly before start()");
        evaluator.start();
        assertEquals(expectedName, evaluator.getName(), "Name must remain unchanged after start()");
    }

    /**
     * Verify that stop() resets the started flag after a successful start().
     */
    @Test
    @DisplayName("stop() clears started flag")
    void testStopResetsStarted() {
        evaluator.start();
        assertTrue(evaluator.isStarted(), "Precondition: evaluator must be started before calling stop()");
        evaluator.stop();
        assertFalse(evaluator.isStarted(), "Evaluator should not be started after stop() is called");
    }
}
