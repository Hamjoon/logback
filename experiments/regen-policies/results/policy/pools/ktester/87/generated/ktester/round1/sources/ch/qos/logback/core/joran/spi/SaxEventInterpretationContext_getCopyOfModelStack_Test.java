package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.util.Stack;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
// <-- added for assert* methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getCopyOfModelStack_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    // ----- system under test ------------------------------------------------
    private SaxEventInterpretationContext interpretationContext;

    // ----- test data --------------------------------------------------------
    private Model modelA;

    private Model modelB;

    private Model modelC;

    /**
     * The Logback context – not used in the tests but kept for API compatibility.
     */
//     final Context context;

    /**
     * The interpreter that drives the parsing – also not used in the tests.
     */
//     final SaxEventInterpreter interpreter;

    /**
     * The internal stack that holds {@link Model} objects.
     */
    final Stack<Model> modelStack = new Stack<>();

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for every test
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // simple mock models – identity is enough
        modelA = mock(Model.class);
        modelB = mock(Model.class);
        modelC = mock(Model.class);
        // populate the internal stack using the public API of the class under test
        interpretationContext.pushModel(modelA);
        interpretationContext.pushModel(modelB);
        interpretationContext.pushModel(modelC);
    }

    @AfterEach
    void teardownAfterEach() {
        interpretationContext = null;
        modelA = null;
        modelB = null;
        modelC = null;
    }

    /**
     * Push a {@link Model} onto the internal stack.
     *
     * @param model the model to push; may be {@code null}
     */
    public void pushModel(Model model) {
        modelStack.push(model);
    }

    /**
     * Pop the top {@link Model} from the internal stack.
     *
     * @return the popped model, or {@code null} if the stack is empty
     */
    public Model popModel() {
        return modelStack.isEmpty() ? null : modelStack.pop();
    }

    /**
     * Return the {@link Model} at the top of the model stack, may return {@code null}.
     *
     * @return the top model or {@code null} if the stack is empty
     */
    public Model peekModel() {
        return modelStack.isEmpty() ? null : modelStack.peek();
    }

    /**
     * Check whether the internal model stack is empty.
     *
     * @return {@code true} if the stack contains no elements
     */
    public boolean isModelStackEmpty() {
        return modelStack.isEmpty();
    }

    /**
     * Return a shallow copy of the internal {@link #modelStack}.
     *
     * <p>The returned {@link Stack} must be a *different* instance from the internal
     * one, but it must contain the same elements in the same order. Subsequent
     * modifications of either stack must not affect the other.</p>
     *
     * @return a new {@link Stack} containing the same {@link Model} references
     */
    public Stack<Model> getCopyOfModelStack() {
        Stack<Model> copy = new Stack<>();
        copy.addAll(this.modelStack);
        return copy;
    }

//     @Test
//     void getCopyOfModelStack_returnsIndependentCopyWithSameElements() {
//         // WHEN
//         Stack<Model> copy = interpretationContext.getCopyOfModelStack();
//         // THEN – the copy is a different instance
//         Stack<Model> internal = getInternalStack(interpretationContext);
//         assertNotSame(internal, copy, "The returned stack should be a new instance, not the internal one.");
//         // AND – it contains the same elements in the same order
//         assertEquals(3, copy.size(), "Copy should contain exactly three elements.");
//         assertEquals(modelA, copy.get(0));
//         assertEquals(modelB, copy.get(1));
//         assertEquals(modelC, copy.get(2));
//         // AND – modifying the copy does not affect the original stack
//         copy.pop();
//         assertEquals(2, copy.size(), "Copy size should decrease after pop.");
//         assertEquals(3, internal.size(), "Original stack size must remain unchanged.");
//         assertEquals(modelC, interpretationContext.peekModel(), "Top element of original stack must still be modelC.");
//     }

    /**
     * Group: Empty Model Stack
     *
     * <p>When the internal {@code modelStack} is empty, {@code getCopyOfModelStack()}
     * must return a new empty {@link Stack} that is a different object from the
     * internal stack.
     */
//     @Test
//     void getCopyOfModelStack_whenStackIsEmpty_returnsIndependentEmptyStack() {
//         // GIVEN – a fresh context with an empty internal stack
//         SaxEventInterpretationContext emptyContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
//         Stack<Model> internal = getInternalStack(emptyContext);
//         assertTrue(internal.isEmpty(), "Pre‑condition: internal stack must be empty");
//         // WHEN
//         Stack<Model> copy = emptyContext.getCopyOfModelStack();
//         // THEN – the copy is a new instance
//         assertNotSame(internal, copy, "Returned stack must be a different object from the internal stack");
//         // AND – the copy is empty
//         assertEquals(0, copy.size(), "Returned stack should be empty");
//         // AND – modifications to the internal stack after the copy do NOT affect the copy
//         Model extra = mock(Model.class);
//         emptyContext.pushModel(extra);
//         assertEquals(0, copy.size(), "Copy must remain empty after the internal stack is modified");
//     }

    /**
     * Group: Non‑empty Model Stack
     *
     * <p>When the internal {@code modelStack} holds several {@link Model} objects,
     * {@code getCopyOfModelStack()} should produce a shallow copy with identical
     * elements in the same order, but the copy must be a distinct {@link Stack}
     * instance. Subsequent modifications to either stack must not affect the other.
     */
//     @Test
//     void getCopyOfModelStack_whenStackIsNonEmpty_returnsIndependentCopyWithSameElements() {
//         // WHEN
//         Stack<Model> copy = interpretationContext.getCopyOfModelStack();
//         // THEN – the copy is a different instance
//         Stack<Model> internal = getInternalStack(interpretationContext);
//         assertNotSame(internal, copy, "The returned stack should be a new instance, not the internal one.");
//         // AND – it contains the same elements in the same order
//         assertEquals(3, copy.size(), "Copy should contain exactly three elements.");
//         assertEquals(modelA, copy.get(0), "First element must be modelA");
//         assertEquals(modelB, copy.get(1), "Second element must be modelB");
//         assertEquals(modelC, copy.get(2), "Third element must be modelC");
//         // AND – modifying the copy does not affect the original stack
//         copy.pop();
//         assertEquals(2, copy.size(), "Copy size should decrease after pop.");
//         assertEquals(3, internal.size(), "Original stack size must remain unchanged.");
//         assertEquals(modelC, interpretationContext.peekModel(), "Top element of original stack must still be modelC.");
//         // AND – modifying the original stack after the copy does not affect the copy
//         Model modelD = mock(Model.class);
//         interpretationContext.pushModel(modelD);
//         assertEquals(3, copy.size(), "Copy size must stay unchanged after internal stack mutation.");
//         assertEquals(modelD, interpretationContext.peekModel(), "Top element of internal stack should now be modelD.");
//     }

    /**
     * Helper to obtain the private {@code modelStack} field from a
     * {@link SaxEventInterpretationContext} instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private Stack<Model> getInternalStack(SaxEventInterpretationContext ctx) throws Exception {
        Field f = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        f.setAccessible(true);
        return (Stack<Model>) f.get(ctx);
    }
}