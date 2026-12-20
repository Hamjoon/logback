package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Stack;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_isModelStackEmpty_Test {

    @Mock
    Context // mocked Context – no real behaviour required
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for every test so that the internal stacks start empty
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        mic = null;
    }

    @Test
    @DisplayName("isModelStackEmpty() returns true on a newly created context")
    void shouldReturnTrueWhenModelStackIsEmpty() {
        // GIVEN – a freshly constructed ModelInterpretationContext (setup in @BeforeEach)
        // WHEN
        boolean empty = mic.isModelStackEmpty();
        // THEN
        assertTrue(empty, "Model stack should be empty immediately after construction");
    }

    @Test
    @DisplayName("isModelStackEmpty() returns false after a model has been pushed")
    void shouldReturnFalseWhenModelStackIsNotEmpty(@Mock Model dummyModel) {
        // GIVEN – a context with one model already on the stack
        // push a mock Model onto the internal stack
        mic.pushModel(dummyModel);
        // WHEN
        boolean empty = mic.isModelStackEmpty();
        // THEN
        assertFalse(empty, "Model stack should not be empty after a model has been pushed");
    }

    @Test
    @DisplayName("isModelStackEmpty() returns true after pushing and then popping a model")
    void shouldReturnTrueAfterPushAndPop(@Mock Model dummyModel) {
        // GIVEN – push a model, then pop it
        mic.pushModel(dummyModel);
        // remove the model again
        Model popped = mic.popModel();
        assertNotNull(popped, "Popped model should be the same as the one that was pushed");
        // WHEN
        boolean empty = mic.isModelStackEmpty();
        // THEN
        assertTrue(empty, "Model stack should be empty after the only model has been popped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("isModelStackEmpty() returns true after pushing two models and popping both")
    void shouldReturnTrueAfterMultiplePushesAndPops(@Mock Model firstModel, @Mock Model secondModel) {
        // GIVEN – push two models
        mic.pushModel(firstModel);
        mic.pushModel(secondModel);
        // WHEN – pop them in LIFO order
        Model poppedSecond = mic.popModel();
        Model poppedFirst = mic.popModel();
        // sanity checks
        assertSame(secondModel, poppedSecond, "Second pop should return the second model");
        assertSame(firstModel, poppedFirst, "First pop should return the first model");
        // THEN – stack must be empty
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after both models have been popped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("isModelStackEmpty() returns false after pushing a null model")
    void shouldReturnFalseWhenNullModelPushed() {
        // GIVEN – push a null reference (allowed by pushModel)
        mic.pushModel(null);
        // WHEN
        boolean empty = mic.isModelStackEmpty();
        // THEN
        assertFalse(empty, "Model stack should be non‑empty even if the pushed element is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("isModelStackEmpty() remains false after peekModel()")
    void shouldRemainNonEmptyAfterPeek(@Mock Model dummyModel) {
        // GIVEN – push a model
        mic.pushModel(dummyModel);
        // WHEN – peek without popping
        Model peeked = mic.peekModel();
        assertSame(dummyModel, peeked, "peekModel should return the model on top of the stack");
        // THEN – stack is still non‑empty
        assertFalse(mic.isModelStackEmpty(), "Model stack should stay non‑empty after peekModel()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("isModelStackEmpty() throws NullPointerException when internal modelStack is null")
    void shouldThrowNPEWhenModelStackIsNull() throws Exception {
        // GIVEN – use reflection to nullify the internal field
        Field modelStackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        modelStackField.setAccessible(true);
        // simulate a corrupted internal state
        modelStackField.set(mic, null);
        // WHEN / THEN – invoking the method must throw NPE
        assertThrows(NullPointerException.class, mic::isModelStackEmpty, "Calling isModelStackEmpty() with a null internal stack should throw NPE");
    }
}
