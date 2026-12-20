package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Stack;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_pushModel_Test {

    // -------------------------------------------------------------------------
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    /**
     * A minimal {@link Model} implementation that carries a name. It is only
     * needed for the purpose of these unit tests; the real {@code Model}
     * hierarchy in Logback is far richer.
     */
    private static class SimpleModel extends Model {

        private final String name;

        SimpleModel(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "SimpleModel{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of SaxEventInterpretationContext initialises an empty
        // modelStack. No special behaviour is required from the collaborators for
        // the pushModel tests, therefore simple mocks are sufficient.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Sets the private {@code modelStack} field to the supplied value via
     * reflection.
     *
     * @param newStack the stack to inject (may be {@code null})
     */
    private void setInternalStack(Stack<Model> newStack) {
        try {
            Field f = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            f.set(interpretationContext, newStack);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void pushModelAddsModelToStack() {
        // GIVEN
        Model model = mock(Model.class);
        // pre‑condition: the stack must be empty
        assertTrue(interpretationContext.isModelStackEmpty(), "Model stack should be empty before push");
        // WHEN
        interpretationContext.pushModel(model);
        // THEN
        assertFalse(interpretationContext.isModelStackEmpty(), "Model stack should contain an element after push");
        assertSame(model, interpretationContext.peekModel(), "The model on top of the stack must be the one that was pushed");
    }

    @Test
    void pushModelMultipleTimesPreservesOrder() {
        // GIVEN
        Model firstModel = mock(Model.class);
        Model secondModel = mock(Model.class);
        // WHEN – push first, then second
        interpretationContext.pushModel(firstModel);
        interpretationContext.pushModel(secondModel);
        // THEN – the top of the stack is the second model
        assertSame(secondModel, interpretationContext.peekModel(), "The most recently pushed model should be on top of the stack");
        // POP should return models in LIFO order
        Model poppedSecond = interpretationContext.popModel();
        assertSame(secondModel, poppedSecond, "First pop should return the second model");
        Model poppedFirst = interpretationContext.popModel();
        assertSame(firstModel, poppedFirst, "Second pop should return the first model");
        // After popping everything the stack must be empty again
        assertTrue(interpretationContext.isModelStackEmpty(), "Model stack should be empty after popping all elements");
    }

    @Test
    void pushModelDoesNotAcceptNull() {
        // GIVEN
        Model nullModel = null;
        // WHEN / THEN – pushing a null model should NOT throw an exception
        assertDoesNotThrow(() -> interpretationContext.pushModel(nullModel), "pushModel(null) should not throw");
        // Verify the stack now contains the null element
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack must report non‑empty after pushing null");
        assertNull(interpretationContext.peekModel(), "peekModel() should return null after a null push");
        assertEquals(1, interpretationContext.getCopyOfModelStack().size(), "Stack size must be 1 even when the stored element is null");
    }

    /**
     * Retrieves the private {@code modelStack} field via reflection.
     *
     * @return the internal {@link Stack} used by the context
     */
    @SuppressWarnings("unchecked")
    private Stack<Model> getInternalStack() {
        try {
            Field f = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            return (Stack<Model>) f.get(interpretationContext);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("pushModel_singleModel – push a single non‑null Model")
    void pushModel_singleModel() {
        // GIVEN: a concrete (but simple) Model instance
        Model model = new SimpleModel("first");
        // pre‑condition: the stack is empty
        assertTrue(interpretationContext.isModelStackEmpty(), "Model stack should be empty before the first push");
        // WHEN
        interpretationContext.pushModel(model);
        // THEN
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack must report non‑empty after a push");
        assertSame(model, interpretationContext.peekModel(), "peekModel() should return the model that was pushed");
        // verify size via the public copy method
        assertEquals(1, interpretationContext.getCopyOfModelStack().size(), "Internal stack size should be 1");
    }

    @Test
    @DisplayName("pushModel_nullModel – stack accepts null values")
    void pushModel_nullModel() {
        // GIVEN: a null model reference
        Model nullModel = null;
        // pre‑condition: stack is empty
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should start empty");
        // WHEN
        interpretationContext.pushModel(nullModel);
        // THEN
        // The stack should no longer be considered empty because it now holds
        // a null element.
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack must report non‑empty after pushing null");
        assertNull(interpretationContext.peekModel(), "peekModel() should return null after a null push");
        assertEquals(1, interpretationContext.getCopyOfModelStack().size(), "Stack size must be 1 even when the stored element is null");
    }

    @Test
    @DisplayName("pushModel_uninitializedStack – NullPointerException when internal stack is null")
    void pushModel_uninitializedStack() {
        // GIVEN: force the internal modelStack field to be null
        setInternalStack(null);
        // AND: a non‑null model to attempt to push
        Model model = new SimpleModel("any");
        // WHEN / THEN: invoking pushModel should throw NPE because the method
        // tries to call push on a null reference.
        assertThrows(NullPointerException.class, () -> interpretationContext.pushModel(model), "pushModel should throw NullPointerException when internal stack is null");
    }
}
