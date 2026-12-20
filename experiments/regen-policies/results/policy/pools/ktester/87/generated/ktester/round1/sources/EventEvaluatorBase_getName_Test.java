package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EventEvaluatorBase_getName_Test {

    private TestEventEvaluator evaluator;

    /**
     * Simple concrete implementation used only for testing the base class behavior.
     */
    private static class TestEventEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            // No evaluation logic needed for the getName() tests.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        evaluator = new TestEventEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        evaluator = null;
    }

    @Test
    @DisplayName("getName() returns null when no name has been set")
    void getNameReturnsNullByDefault() {
        // Given – a freshly created evaluator (no name set)
        // When
        String name = evaluator.getName();
        // Then
        assertNull(name, "Expected name to be null before any call to setName()");
    }

    @Test
    @DisplayName("getName() returns the value previously set via setName(String)")
    void getNameReturnsPreviouslySetValue() {
        // Given
        String expectedName = "myEvaluator";
        evaluator.setName(expectedName);
        // When
        String actualName = evaluator.getName();
        // Then
        assertEquals(expectedName, actualName, "getName() should return the name that was set via setName()");
    }

    @ParameterizedTest(name = "[{index}] setName({0}) → getName() = {1}")
    @CsvSource({ // empty string should be returned unchanged
    "'', ''", "'SimpleName', SimpleName" })
    @DisplayName("getName() reflects the exact string that was set, including empty strings")
    void getNameReflectsSetValue(String setValue, String expected) {
        // Given
        evaluator.setName(setValue);
        // When
        String actual = evaluator.getName();
        // Then
        assertEquals(expected, actual, "getName() must return exactly the string passed to setName()");
    }

    @Test
    @DisplayName("getName() returns null after explicitly setting the name to null")
    void getNameReturnsNullWhenSetToNull() {
        // Given
        evaluator.setName(null);
        // When
        String actual = evaluator.getName();
        // Then
        assertNull(actual, "After setName(null) getName() should return null");
    }

    @Test
    @DisplayName("Lifecycle start() does not modify the stored name")
    void getNameUnchangedAfterStart() {
        // Given
        String expected = "StartedName";
        evaluator.setName(expected);
        // When
        // invoke lifecycle method
        evaluator.start();
        String actual = evaluator.getName();
        // Then
        assertEquals(expected, actual, "Calling start() must not change the name stored by the evaluator");
    }

    @Test
    @DisplayName("Lifecycle stop() does not modify the stored name")
    void getNameUnchangedAfterStop() {
        // Given
        String expected = "StoppedName";
        evaluator.setName(expected);
        // When
        // invoke lifecycle method
        evaluator.stop();
        String actual = evaluator.getName();
        // Then
        assertEquals(expected, actual, "Calling stop() must not change the name stored by the evaluator");
    }
}
