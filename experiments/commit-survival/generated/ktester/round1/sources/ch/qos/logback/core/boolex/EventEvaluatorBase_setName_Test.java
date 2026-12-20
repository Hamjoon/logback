package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class EventEvaluatorBase_setName_Test {

    private TestEventEvaluator evaluator;

    /**
     * Simple concrete implementation used only for testing the base class behaviour.
     */
    private static class TestEventEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            // irrelevant for the current tests
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        evaluator = new TestEventEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard reference – helps GC in long test suites.
        evaluator = null;
    }

    private static Stream<Arguments> provideSuccessfulNameAssignments() {
        return Stream.of(// typical non‑null value
        Arguments.of("myEvaluator"), // null is allowed
        Arguments.of((String) null), // empty string is allowed
        Arguments.of(""));
    }

    private static Stream<Arguments> provideIllegalStateScenarios() {
        return Stream.of(// non‑null initial, non‑null second (different)
        Arguments.of("first", "second"), // initial null, second non‑null
        Arguments.of(null, "any"), // initial empty, second non‑null
        Arguments.of("", "newName"), // initial non‑null, second null
        Arguments.of("initial", null), // initial non‑null, second same value
        Arguments.of("duplicate", "duplicate"));
    }

    @Test
    @DisplayName("setName sets the name when it has not been set before")
    void setNameWhenNotSet() {
        // given
        String expectedName = "myEvaluator";
        // when
        evaluator.setName(expectedName);
        // then
        assertEquals(expectedName, evaluator.getName(), "The name should be stored and returned by getName()");
    }

    @Test
    @DisplayName("setName throws IllegalStateException if name is already set")
    void setNameWhenAlreadySet() {
        // given
        evaluator.setName("first");
        // when / then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> evaluator.setName("second"), "Calling setName a second time must throw IllegalStateException");
        assertEquals("name has been already set", exception.getMessage(), "Exception message should match the contract");
    }

    /**
     * Verify that a first call to {@code setName} stores the supplied value
     * (including {@code null} and empty string) and does not throw.
     */
    @ParameterizedTest(name = "[{index}] setName(''{0}'') → getName() = ''{0}''")
    @MethodSource("provideSuccessfulNameAssignments")
    @DisplayName("setName - successful assignment")
    void setNameSuccessfulAssignment(String nameToSet) {
        // when
        assertDoesNotThrow(() -> evaluator.setName(nameToSet), "First call to setName should never throw, even with null or empty values");
        // then
        assertEquals(nameToSet, evaluator.getName(), "After successful setName, getName() must return the exact value that was set");
    }

    /**
     * Parameterized test covering all scenarios where {@code setName}
     * is invoked a second time. The first call establishes the initial state
     * (which may be null, empty or any string). The second call must
     * throw {@link IllegalStateException} and must not modify the stored name.
     */
    @ParameterizedTest(name = "[{index}] initial=''{0}'', second=''{1}'' → exception")
    @MethodSource("provideIllegalStateScenarios")
    @DisplayName("setName - illegal state when already set")
    void setNameIllegalStateWhenAlreadySet(String initialName, String secondName) {
        // given – establish the initial name (may be null)
        assertDoesNotThrow(() -> evaluator.setName(initialName), "First call to setName should succeed for any initial value");
        // when / then – second call must fail
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> evaluator.setName(secondName), "A second call to setName must throw IllegalStateException regardless of the argument");
        assertEquals("name has been already set", ex.getMessage(), "Exception message must match the contract");
        // the stored name must remain unchanged
        assertEquals(initialName, evaluator.getName(), "After the exception the original name must stay unchanged");
    }
}
