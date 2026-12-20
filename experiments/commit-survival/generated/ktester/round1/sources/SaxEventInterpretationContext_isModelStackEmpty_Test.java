package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Stack;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_isModelStackEmpty_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    // ----- Object under test ------------------------------------------------
    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by @ExtendWith(MockitoExtension.class) but kept for clarity)
        MockitoAnnotations.openMocks(this);
        // Create a fresh instance for every test to guarantee isolation.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        interpretationContext = null;
    }

    private static Stream<Integer> provideModelCounts() {
        // The JSON test pushes three models, but we also test 2 and 5 for robustness.
        return Stream.of(2, 3, 5);
    }

    // ----- Tests ------------------------------------------------------------
    @Test
    void whenModelStackIsEmpty_isModelStackEmptyReturnsTrue() {
        // Given: a newly created interpretation context (modelStack is empty)
        // When:
        boolean result = interpretationContext.isModelStackEmpty();
        // Then:
        assertTrue(result, "Model stack should be reported as empty on a fresh context");
    }

    @Test
    void whenModelStackHasElements_isModelStackEmptyReturnsFalse() {
        // Given:
        Model mockModel = mock(Model.class);
        interpretationContext.pushModel(mockModel);
        // When:
        boolean result = interpretationContext.isModelStackEmpty();
        // Then:
        assertFalse(result, "Model stack should not be empty after a model has been pushed");
    }

    @Test
    void afterPoppingAllModels_isModelStackEmptyReturnsTrueAgain() {
        // Given:
        Model mockModel1 = mock(Model.class);
        Model mockModel2 = mock(Model.class);
        interpretationContext.pushModel(mockModel1);
        interpretationContext.pushModel(mockModel2);
        // Ensure stack is not empty before pop
        assertFalse(interpretationContext.isModelStackEmpty());
        // When: pop both models
        interpretationContext.popModel();
        interpretationContext.popModel();
        // Then:
        assertTrue(interpretationContext.isModelStackEmpty(), "Model stack should be empty after all models have been popped");
    }

    /**
     * Push a non‑null Model instance onto the internal stack.
     */
    @Test
    void whenModelStackHasOneElement_isModelStackEmptyReturnsFalse() {
        Model model = mock(Model.class);
        interpretationContext.pushModel(model);
        assertFalse(interpretationContext.isModelStackEmpty(), "Expected false because a model has been pushed onto the stack");
    }

    /**
     * Push three distinct Model instances onto the stack.
     */
    @ParameterizedTest(name = "push {0} models → isModelStackEmpty should be false")
    @MethodSource("provideModelCounts")
    void whenModelStackHasMultipleElements_isModelStackEmptyReturnsFalse(int count) {
        // Push the requested number of mock models.
        for (int i = 0; i < count; i++) {
            interpretationContext.pushModel(mock(Model.class));
        }
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack with " + count + " elements must not be reported as empty");
    }

    /**
     * Push a Model then pop it – the stack should become empty again.
     */
    @Test
    void afterPushThenPop_isModelStackEmptyReturnsTrueAgain() {
        Model model = mock(Model.class);
        interpretationContext.pushModel(model);
        // sanity check: not empty before pop
        assertFalse(interpretationContext.isModelStackEmpty());
        // remove the only element
        interpretationContext.popModel();
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping the only model");
    }

    /**
     * Push a null reference onto the stack – the stack is still non‑empty.
     */
    @Test
    void whenNullModelPushed_isModelStackEmptyReturnsFalse() {
        // allowed by implementation
        interpretationContext.pushModel(null);
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack containing a null entry must be reported as non‑empty");
    }

    /**
     * Force the internal modelStack field to null and expect NPE.
     */
    @Test
    void whenInternalStackIsNull_isModelStackEmptyThrowsNullPointerException() throws Exception {
        // Use reflection to set the private field to null.
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, null);
        // The method should now throw NPE because it dereferences the field.
        assertThrows(NullPointerException.class, () -> interpretationContext.isModelStackEmpty(), "Calling isModelStackEmpty() with a null internal stack must throw NPE");
    }
}
