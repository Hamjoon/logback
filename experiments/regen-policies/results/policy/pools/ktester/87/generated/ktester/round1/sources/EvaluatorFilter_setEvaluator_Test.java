package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_setEvaluator_Test {

    private EvaluatorFilter<Object> filter;

    @Mock
    private EventEvaluator<Object> mockEvaluator;

    /**
     * Simple concrete {@link EventEvaluator} used for the non‑mock test cases.
     *
     * @param <E> the type of the event
     */
    private static class SimpleEventEvaluator<E> extends ContextAwareBase implements EventEvaluator<E> {

        // optional identifier for debugging
        private String name;

        // LifeCycle state
        private boolean started = false;

        SimpleEventEvaluator() {
            this.name = "";
        }

        SimpleEventEvaluator(String name) {
            this.name = name;
        }

        @Override
        public boolean evaluate(E event) throws EvaluationException {
            // For the purpose of these tests the evaluation result is irrelevant.
            return false;
        }

        /**
         * Required by {@link EventEvaluator}. Sets the evaluator's name.
         */
        @Override
        public void setName(String name) {
            this.name = name;
        }

        /**
         * Optional getter – not required by the interface for the tests,
         * but useful for completeness.
         */
        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return "SimpleEventEvaluator{" + "name='" + name + '\'' + '}';
        }

        /* -----------------------------------------------------------------
         * LifeCycle implementation (required because EventEvaluator extends
         * LifeCycle and ContextAwareBase in this version does not provide it).
         * ----------------------------------------------------------------- */
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter instance before each test.
        filter = new EvaluatorFilter<>();
    }

    private static Stream<Arguments> provideNonNullEvaluators() {
        return Stream.of(Arguments.of("SimpleEventEvaluator with default constructor", new SimpleEventEvaluator<>()), Arguments.of("SimpleEventEvaluator with name \"first\"", new SimpleEventEvaluator<>("first")));
    }

    @Test
    void setEvaluator_shouldStoreEvaluatorAndBeRetrievableViaGetter() {
        // Given: a mock EventEvaluator (provided by @Mock)
        // When: the evaluator is set on the filter
        filter.setEvaluator(mockEvaluator);
        // Then: getEvaluator should return the same instance that was set
        assertSame(mockEvaluator, filter.getEvaluator(), "EvaluatorFilter#getEvaluator should return the evaluator set via setEvaluator");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNonNullEvaluators")
    void setEvaluator_nonNullEvaluator_isRetrievable(String description, EventEvaluator<Object> evaluator) {
        // When: set a non‑null evaluator
        filter.setEvaluator(evaluator);
        // Then: the same instance must be returned by the getter
        assertSame(evaluator, filter.getEvaluator(), "Evaluator should be stored and returned unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setEvaluator_nullEvaluator_clearsReference() {
        // Given: a previously set evaluator (to ensure the field is not already null)
        filter.setEvaluator(new SimpleEventEvaluator<>());
        // When: set null
        filter.setEvaluator(null);
        // Then: getter must return null
        assertNull(filter.getEvaluator(), "Setting a null evaluator should clear the internal reference");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setEvaluator_subsequentCall_overwritesPreviousEvaluator() {
        // First evaluator
        SimpleEventEvaluator<Object> first = new SimpleEventEvaluator<>("first");
        filter.setEvaluator(first);
        assertSame(first, filter.getEvaluator(), "First evaluator should be stored correctly");
        // Second evaluator – should replace the first one
        SimpleEventEvaluator<Object> second = new SimpleEventEvaluator<>("second");
        filter.setEvaluator(second);
        assertSame(second, filter.getEvaluator(), "Second evaluator should replace the first one");
    }
}
