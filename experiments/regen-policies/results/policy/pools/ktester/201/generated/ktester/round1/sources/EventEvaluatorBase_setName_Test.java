package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class EventEvaluatorBase_setName_Test {

    private DummyEventEvaluator evaluator;

    /**
     * Simple concrete implementation of the abstract {@link EventEvaluatorBase}.
     */
    private static class DummyEventEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for the setName tests.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new DummyEventEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        evaluator = null;
    }

    /**
     * Supplies the values for the successful‑assignment test (including {@code null}).
     */
    private static Stream<String> provideSuccessfulAssignments() {
        return Stream.of(// regular non‑null name
        "myEvent", // explicit null – allowed by the implementation
        null);
    }

    /**
     * Supplies combinations of an already‑set name and a subsequent new argument.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideAlreadySetScenarios() {
        return Stream.of(// previous name = empty string, new name = any non‑null value
        Arguments.of("", "secondName"), // previous name = non‑null, new name = null
        Arguments.of("firstName", null), // previous name = whitespace‑only, new name = any value
        Arguments.of("   ", "newName"), // previous name = "firstName", new name = same value
        Arguments.of("firstName", "firstName"));
    }

//     @Test
//     void setName_whenNotSet_shouldStoreName() {
//         // when
//         assertDoesNotThrow(() -> evaluator.setName(inputName), "setName must not throw when the name is not yet set");
//         // then
//         assertEquals(inputName, evaluator.getName(), "The name set via setName should be retrievable via getName");
//     }

//     @Test
//     void setName_whenAlreadySet_shouldThrowIllegalStateException() {
//         // given – initialise the evaluator with a pre‑existing name
//         evaluator.setName(previousName);
//         // when / then – second call must fail
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> evaluator.setName(newName), "Calling setName a second time must throw IllegalStateException");
//         assertEquals("name has been already set", thrown.getMessage(), "Exception message should match the contract");
//         // ensure the original name has not been altered
//         assertEquals(previousName, evaluator.getName(), "The original name must remain unchanged after the exception");
//     }

    @Test
    void setName_whenNotSet_shouldStoreName_original() {
        // given
        String expectedName = "myEvaluator";
        // when
        evaluator.setName(expectedName);
        // then
        assertEquals(expectedName, evaluator.getName(), "The name set via setName should be retrievable via getName");
    }

    @Test
    void setName_whenAlreadySet_shouldThrowIllegalStateException_original() {
        // given
        evaluator.setName("firstName");
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> evaluator.setName("secondName"), "Calling setName a second time must throw IllegalStateException");
        assertEquals("name has been already set", thrown.getMessage(), "Exception message should match the contract");
        // ensure the original name is unchanged
        assertEquals("firstName", evaluator.getName(), "The original name must remain unchanged after the exception");
    }
}