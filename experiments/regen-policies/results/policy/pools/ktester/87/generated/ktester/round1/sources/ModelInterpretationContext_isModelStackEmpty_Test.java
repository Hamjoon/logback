package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_isModelStackEmpty_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test.
        // The constructor only needs a Context (which we mock).
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        // Explicitly nullify the reference to help the GC in long test suites.
        mic = null;
    }

    @Test
    @DisplayName("isModelStackEmpty() returns true when the model stack is empty")
    void shouldReturnTrueWhenStackIsEmpty() {
        // Given: a freshly created ModelInterpretationContext (modelStack is empty)
        // When
        boolean result = mic.isModelStackEmpty();
        // Then
        assertTrue(result, "The model stack should be reported as empty");
    }

    @Test
    @DisplayName("isModelStackEmpty() returns false when the model stack contains at least one model")
    void shouldReturnFalseWhenStackIsNotEmpty(@Mock Model mockModel) {
        // Given: a ModelInterpretationContext with a model pushed onto its stack
        // use public API, no private field access
        mic.pushModel(mockModel);
        // When
        boolean result = mic.isModelStackEmpty();
        // Then
        assertFalse(result, "The model stack should be reported as not empty");
    }

    @Test
    @DisplayName("isModelStackEmpty() returns true after pushing a model and then popping it")
    void shouldReturnTrueAfterPushAndPop(@Mock Model mockModel) {
        // Given: a model is pushed onto the stack
        mic.pushModel(mockModel);
        // And: the same model is popped, leaving the stack empty again
        Model popped = mic.popModel();
        assertSame(mockModel, popped, "The popped model should be the one that was pushed");
        // When
        boolean result = mic.isModelStackEmpty();
        // Then
        assertTrue(result, "After popping the only element, the model stack should be empty");
    }
}
