package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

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

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Prepare simple model objects – they can be simple mocks because we only
        // care about identity, not behaviour.
        modelA = org.mockito.Mockito.mock(Model.class);
        modelB = org.mockito.Mockito.mock(Model.class);
        modelC = org.mockito.Mockito.mock(Model.class);
        // Populate the internal stack using the public API.
        interpretationContext.pushModel(modelA);
        interpretationContext.pushModel(modelB);
        interpretationContext.pushModel(modelC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        interpretationContext = null;
        modelA = null;
        modelB = null;
        modelC = null;
    }

    @Test
    void getCopyOfModelStack_returnsIndependentCopyWithSameElements() {
        // GIVEN – the context has three models on its stack (set up in @BeforeEach)
        // WHEN
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // THEN – the copy is a different instance
        assertNotSame(interpretationContext.modelStack, copy, "The returned stack should be a new instance, not the internal one.");
        // AND – it contains the same elements in the same order
        assertEquals(3, copy.size(), "Copy should contain exactly three elements.");
        // Stack iteration order is the order of insertion (Vector's iterator), so
        // the first element should be modelA, then modelB, then modelC.
        assertEquals(modelA, copy.get(0));
        assertEquals(modelB, copy.get(1));
        assertEquals(modelC, copy.get(2));
        // AND – modifying the copy does not affect the original stack
        // removes modelC from the copy
        copy.pop();
        assertEquals(2, copy.size(), "Copy size should decrease after pop.");
        assertEquals(3, interpretationContext.modelStack.size(), "Original stack size must remain unchanged.");
        assertEquals(modelC, interpretationContext.peekModel(), "Top element of original stack must still be modelC.");
    }

    /**
     * Group: Empty Model Stack
     *
     * <p>When the internal {@code modelStack} is empty, {@code getCopyOfModelStack()}
     * must return a new empty {@link Stack} that is a different object from the
     * internal stack.
     */
    @Test
    void getCopyOfModelStack_whenStackIsEmpty_returnsIndependentEmptyStack() {
        // GIVEN – a fresh context with an empty internal stack
        SaxEventInterpretationContext emptyContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // sanity check: internal stack should be empty
        assertTrue(emptyContext.isModelStackEmpty(), "Pre‑condition: internal stack must be empty");
        // WHEN
        Stack<Model> copy = emptyContext.getCopyOfModelStack();
        // THEN – the copy is a new instance
        assertNotSame(emptyContext.modelStack, copy, "Returned stack must be a different object from the internal stack");
        // AND – the copy is empty
        assertEquals(0, copy.size(), "Returned stack should be empty");
        // AND – modifications to the internal stack after the copy do NOT affect the copy
        Model extra = mock(Model.class);
        emptyContext.pushModel(extra);
        assertEquals(0, copy.size(), "Copy must remain empty after the internal stack is modified");
    }

    /**
     * Group: Non‑empty Model Stack
     *
     * <p>When the internal {@code modelStack} holds several {@link Model} objects,
     * {@code getCopyOfModelStack()} should produce a shallow copy with identical
     * elements in the same order, but the copy must be a distinct {@link Stack}
     * instance. Subsequent modifications to either stack must not affect the other.
     */
    @Test
    void getCopyOfModelStack_whenStackIsNonEmpty_returnsIndependentCopyWithSameElements() {
        // GIVEN – the context has three models on its stack (set up in @BeforeEach)
        // WHEN
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // THEN – the copy is a different instance
        assertNotSame(interpretationContext.modelStack, copy, "The returned stack should be a new instance, not the internal one.");
        // AND – it contains the same elements in the same order
        assertEquals(3, copy.size(), "Copy should contain exactly three elements.");
        // Stack iteration order follows insertion order (Vector's iterator)
        assertEquals(modelA, copy.get(0), "First element must be modelA");
        assertEquals(modelB, copy.get(1), "Second element must be modelB");
        assertEquals(modelC, copy.get(2), "Third element must be modelC");
        // AND – modifying the copy does not affect the original stack
        // removes modelC from the copy
        copy.pop();
        assertEquals(2, copy.size(), "Copy size should decrease after pop.");
        assertEquals(3, interpretationContext.modelStack.size(), "Original stack size must remain unchanged.");
        assertEquals(modelC, interpretationContext.peekModel(), "Top element of original stack must still be modelC.");
        // AND – modifying the original stack after the copy does not affect the copy
        Model modelD = mock(Model.class);
        interpretationContext.pushModel(modelD);
        assertEquals(3, copy.size(), "Copy size must stay unchanged after internal stack mutation.");
        assertEquals(modelD, interpretationContext.peekModel(), "Top element of internal stack should now be modelD.");
    }
}
