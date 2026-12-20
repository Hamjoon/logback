package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// retained to match the supplied template; not used here
@ExtendWith(MockitoExtension.class)
class Model_getLineNumber_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // default constructor
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test reuse.
        model = null;
    }

    /**
     * Verify that a newly created {@code Model} reports a line number of {@code 0}
     * (the default value for an {@code int} field).
     */
    @Test
    void getLineNumber_returnsDefaultZero_whenNotSet() {
        // Given – a fresh Model instance (created in @BeforeEach)
        // When
        int lineNumber = model.getLineNumber();
        // Then
        assertEquals(0, lineNumber, "The default line number of a newly constructed Model should be 0.");
    }

    /**
     * Verify that {@code setLineNumber(int)} correctly updates the value returned by
     * {@code getLineNumber()}.
     */
    @Test
    void setLineNumber_updatesValueReturnedByGetLineNumber() {
        // Given
        int expected = 42;
        // When
        model.setLineNumber(expected);
        int actual = model.getLineNumber();
        // Then
        assertEquals(expected, actual, "After calling setLineNumber, getLineNumber should return the value that was set.");
    }

    /**
     * Ensure that each Model instance maintains its own line number state.
     */
    @Test
    void lineNumber_isInstanceSpecific() {
        // Given
        Model anotherModel = new Model();
        model.setLineNumber(10);
        anotherModel.setLineNumber(99);
        // When
        int first = model.getLineNumber();
        int second = anotherModel.getLineNumber();
        // Then
        assertAll(() -> assertEquals(10, first, "First model should retain its own line number."), () -> assertEquals(99, second, "Second model should retain its own line number."));
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a new instance that
     * preserves the original's {@code lineNumber}. The duplicated model must
     * be independent – changes to the original after duplication must not affect
     * the copy.
     */
    @Test
    void duplicate_preservesLineNumber_and_isIndependent() {
        // Given: an original model with a specific line number
        int originalLineNumber = 123;
        model.setLineNumber(originalLineNumber);
        // When: we duplicate the model
        Model copy = Model.duplicate(model);
        // Then: the copy reports the same line number
        assertEquals(originalLineNumber, copy.getLineNumber(), "Duplicated model should preserve the original's line number.");
        // And: modifying the original does not affect the copy
        model.setLineNumber(999);
        assertEquals(originalLineNumber, copy.getLineNumber(), "Changing the original's line number after duplication must not alter the copy.");
    }
}