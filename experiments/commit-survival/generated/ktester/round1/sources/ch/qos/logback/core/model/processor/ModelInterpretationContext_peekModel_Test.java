package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Stack;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_peekModel_Test {

    @Mock
    Context // mocked Context – no real behaviour required
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test case
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Sets the private {@code modelStack} field to {@code null} via reflection.
     * Used to verify the NullPointerException behaviour.
     */
    private void setModelStackToNull() {
        try {
            Field f = ModelInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            f.set(mic, null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set modelStack to null", e);
        }
    }

    @Test
    void peekModel_returnsTopModel_whenStackIsNotEmpty() {
        // GIVEN
        Model topModel = mock(Model.class);
        // place a model on the stack
        mic.pushModel(topModel);
        // WHEN
        Model result = mic.peekModel();
        // THEN
        assertSame(topModel, result, "peekModel should return the model that is on top of the stack");
        // also verify that the stack size is unchanged after peeking
        assertEquals(1, getModelStackViaReflection().size(), "peekModel must not remove the model from the stack");
    }

    @Test
    void peekModel_throwsEmptyStackException_whenStackIsEmpty() {
        // GIVEN – the model stack is empty (new MIC instance)
        // WHEN / THEN
        assertThrows(EmptyStackException.class, mic::peekModel, "peekModel should throw EmptyStackException when the model stack is empty");
    }

    /**
     * Retrieves the private {@code modelStack} field via reflection.
     *
     * @return the internal {@link Stack} used by the MIC
     */
    @SuppressWarnings("unchecked")
    private Stack<Model> getModelStackViaReflection() {
        try {
            Field f = ModelInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            return (Stack<Model>) f.get(mic);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access modelStack field", e);
        }
    }

    @Test
    void peekModel_returnsCurrentTopModel_multiplePushes() {
        // Push modelA, then modelB, then modelC
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        Model modelC = mock(Model.class);
        mic.pushModel(modelA);
        mic.pushModel(modelB);
        mic.pushModel(modelC);
        // peek should return modelC
        assertSame(modelC, mic.peekModel(), "peekModel should return the most recently pushed model (modelC)");
    }

    @Test
    void peekModel_returnsPreviousModel_afterOnePop() {
        // Push modelA, modelB, modelC then pop once
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        Model modelC = mock(Model.class);
        mic.pushModel(modelA);
        mic.pushModel(modelB);
        mic.pushModel(modelC);
        // removes modelC
        mic.popModel();
        // Now top should be modelB
        assertSame(modelB, mic.peekModel(), "After popping modelC, peekModel should return the new top (modelB)");
    }

    @Test
    void peekModel_returnsNull_whenNullModelIsPushed() {
        // Push a null reference
        mic.pushModel(null);
        // peekModel must return null and not throw
        assertNull(mic.peekModel(), "peekModel should return null when a null model is on the stack");
    }

    @Test
    void peekModel_throwsWhenStackBecomesEmptyAfterPop() {
        // Push a single model and then pop it
        Model model = mock(Model.class);
        mic.pushModel(model);
        // stack is now empty
        mic.popModel();
        // peekModel must now throw EmptyStackException
        assertThrows(EmptyStackException.class, mic::peekModel, "peekModel should throw EmptyStackException after the only model has been popped");
    }

    @Test
    void peekModel_returnsRemainingModel_afterPoppingOneOfTwo() {
        // Push modelA then modelB, pop once (removes modelB)
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        mic.pushModel(modelA);
        mic.pushModel(modelB);
        mic.popModel();
        // peek should now return modelA
        assertSame(modelA, mic.peekModel(), "After popping modelB, peekModel should return the remaining modelA");
    }

    @Test
    void peekModel_doesNotAffectObjectStack() {
        // Push a model onto modelStack
        Model modelA = mock(Model.class);
        mic.pushModel(modelA);
        // Push an arbitrary object onto objectStack
        Object dummy = new Object();
        mic.pushObject(dummy);
        // peekModel must still return modelA
        assertSame(modelA, mic.peekModel(), "peekModel must be independent of the objectStack");
    }

    @Test
    void peekModel_leavesStackSizeUnchanged() {
        // Push two models
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        mic.pushModel(modelA);
        mic.pushModel(modelB);
        Stack<Model> stack = getModelStackViaReflection();
        int sizeBefore = stack.size();
        assertEquals(2, sizeBefore, "Pre‑condition: modelStack should contain two elements");
        // Invoke peekModel
        mic.peekModel();
        // Verify size unchanged
        assertEquals(sizeBefore, stack.size(), "peekModel must not modify the size of the modelStack");
    }

    @Test
    void peekModel_withDuplicateModelReferences() {
        // Create a single model instance and push it twice
        Model modelX = mock(Model.class);
        mic.pushModel(modelX);
        // duplicate reference
        mic.pushModel(modelX);
        // peek should still return modelX (the most recent push)
        assertSame(modelX, mic.peekModel(), "peekModel should return the same instance even when duplicated on the stack");
    }

    @Test
    void peekModel_unaffectedBySetTopModel() {
        // Push modelY onto the stack
        Model modelY = mock(Model.class);
        mic.pushModel(modelY);
        // setTopModel changes a separate field, not the stack
        Model modelZ = mock(Model.class);
        mic.setTopModel(modelZ);
        // peekModel must still return modelY
        assertSame(modelY, mic.peekModel(), "peekModel should ignore the topModel field set via setTopModel()");
    }

    @Test
    void peekModel_throwsNullPointerException_whenInternalStackIsNull() {
        // Use reflection to nullify the internal modelStack
        setModelStackToNull();
        // Expect NPE because peekModel will call peek() on a null reference
        assertThrows(NullPointerException.class, mic::peekModel, "peekModel should throw NullPointerException when internal modelStack is null");
    }
}
