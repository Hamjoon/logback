package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EventEvaluatorBase_setName_Test {

    /**
     * Concrete instance of the abstract {@link EventEvaluatorBase} used for testing.
     */
    private EventEvaluatorBase<String> evaluator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of the abstract EventEvaluatorBase.
        evaluator = new EventEvaluatorBase<String>() {

            @Override
            public boolean evaluate(String event) {
                // Dummy implementation – not used in the current tests.
                return false;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        evaluator = null;
    }

    @Test
    @DisplayName("setName should assign the name when it has not been set before")
    void setNameAssignsNameWhenNotSet() {
        // Given: a fresh evaluator (name is null)
        assertNull(evaluator.name, "Precondition: name should be null before setting");
        // When
        evaluator.setName("myEvaluator");
        // Then
        assertEquals("myEvaluator", evaluator.name, "The name should be stored correctly");
    }

    @Test
    @DisplayName("setName should throw IllegalStateException when name has already been set")
    void setNameThrowsWhenAlreadySet() {
        // Given: name already set
        evaluator.setName("firstName");
        assertEquals("firstName", evaluator.name);
        // When / Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> evaluator.setName("secondName"), "Calling setName a second time must throw IllegalStateException");
        assertEquals("name has been already set", exception.getMessage(), "Exception message should match the contract");
    }

    /**
     * Parameterized test that verifies the first call to {@code setName} stores the provided value.
     *
     * <p>
     * The test includes a {@code null} value to ensure the method accepts it without throwing.
     * </p>
     *
     * @param inputName the name to set (may be {@code null})
     */
    @ParameterizedTest(name = "[{index}] setName(''{0}'') should succeed")
    @CsvSource({ "'firstName'", // JUnit 5 treats the literal NULL as a null reference
    "NULL" })
    @DisplayName("setName should assign the name on first invocation")
    void testSetNameFirstInvocationSucceeds(String inputName) {
        // Pre‑condition: name has not been set yet.
        assertNull(evaluator.name, "Precondition: name should be null before first setName call");
        // When: invoke setName with the supplied parameter.
        assertDoesNotThrow(() -> evaluator.setName(inputName), "First call to setName must not throw any exception");
        // Then: the internal field and the public getter reflect the new value.
        assertEquals(inputName, evaluator.name, "The internal field should store the supplied name");
        assertEquals(inputName, evaluator.getName(), "getName() should return the supplied name");
    }

    /**
     * Verifies that a second call to {@code setName} results in an {@link IllegalStateException}.
     */
    @Test
    @DisplayName("setName should throw IllegalStateException when name has already been set")
    void testSetNameThrowsWhenAlreadySet() {
        // Given: name already set once.
        evaluator.setName("firstName");
        assertEquals("firstName", evaluator.name, "Precondition: name should be set to firstName");
        // When / Then: a second invocation must throw IllegalStateException with the expected message.
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> evaluator.setName("secondName"), "Calling setName a second time must throw IllegalStateException");
        assertEquals("name has been already set", exception.getMessage(), "Exception message should match the contract");
    }
}
