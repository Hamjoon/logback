package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.EmptyStackException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImplicitModelAction_end_Test {

    /**
     * Class under test – we will spy on it to verify calls to addError / addWarn.
     */
    private ImplicitModelAction action;

    /**
     * Mocked interpretation context used by the action.
     */
    @Mock
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Mocked parent model – may be null depending on the test scenario.
     */
    @Mock
    private Model parentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test and wrap it with a spy
        // so that we can verify protected addError / addWarn calls.
        action = spy(new ImplicitModelAction());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(interpretationContext, parentModel);
    }

    /**
     * Scenario:
     *   - The model popped from the context matches the implicit model on the stack.
     *   - A parent model exists.
     * Expected behaviour:
     *   - The implicit model is added as a sub‑model of the parent.
     *   - The implicit‑model stack is popped.
     *   - No error or warning is logged.
     */
    @Test
    void end_WhenModelMatchesAndParentExists_ShouldAddSubModelAndPopStack() throws ActionException {
        // GIVEN
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        // push the implicit model onto the action's internal stack
        action.currentImplicitModelStack.push(implicitModel);
        // The interpretation context will return the *same* instance when popModel() is called.
        when(interpretationContext.popModel()).thenReturn(implicitModel);
        // A parent model is present.
        when(interpretationContext.peekModel()).thenReturn(parentModel);
        // WHEN
        action.end(interpretationContext, "anyElement");
        // THEN
        // The parent model should receive the implicit model as a sub‑model.
        verify(parentModel, times(1)).addSubModel(implicitModel);
        // The internal stack must be empty after the pop.
        assertTrue(action.currentImplicitModelStack.isEmpty(), "Implicit model stack should be empty after successful end()");
        // No error or warning should have been recorded.
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
    }

    /**
     * Scenario:
     *   - The model popped from the context matches the implicit model on the stack.
     *   - No parent model is present (peekModel() returns null).
     * Expected behaviour:
     *   - Two specific warnings are emitted.
     *   - The implicit‑model stack is still popped.
     */
    @Test
    void end_WhenModelMatchesButNoParent_ShouldLogWarningsAndPopStack() throws ActionException {
        // GIVEN
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        action.currentImplicitModelStack.push(implicitModel);
        when(interpretationContext.popModel()).thenReturn(implicitModel);
        // no parent
        when(interpretationContext.peekModel()).thenReturn(null);
        // WHEN
        action.end(interpretationContext, "anyElement");
        // THEN
        // No sub‑model addition because there is no parent.
        verify(parentModel, never()).addSubModel(any());
        // Stack must be empty after the pop.
        assertTrue(action.currentImplicitModelStack.isEmpty(), "Implicit model stack should be empty after end() even when parent is missing");
        // Verify the two expected warnings.
        InOrder inOrder = inOrder(action);
        inOrder.verify(action).addWarn(ErrorCodes.PARENT_MODEL_NOT_FOUND);
        inOrder.verify(action).addWarn(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION);
        // No error should have been logged.
        verify(action, never()).addError(anyString());
    }

    /**
     * Scenario:
     *   - The model popped from the context does NOT match the implicit model on the stack.
     * Expected behaviour:
     *   - An error is logged.
     *   - The implicit‑model stack remains unchanged (no pop).
     */
    @Test
    void end_WhenModelDoesNotMatch_ShouldLogErrorAndLeaveStackIntact() throws ActionException {
        // GIVEN
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        // different instance
        Model otherModel = mock(Model.class);
        action.currentImplicitModelStack.push(implicitModel);
        when(interpretationContext.popModel()).thenReturn(otherModel);
        // peekModel is irrelevant for this branch, but we can leave it unstubbed.
        // WHEN
        action.end(interpretationContext, "anyElement");
        // THEN
        // Verify that an error containing both model representations was added.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(action, times(1)).addError(captor.capture());
        String loggedMessage = captor.getValue();
        assertTrue(loggedMessage.contains(String.valueOf(implicitModel)), "Error message should contain the implicit model");
        assertTrue(loggedMessage.contains(String.valueOf(otherModel)), "Error message should contain the other model");
        // Stack must still contain the original implicit model.
        assertEquals(1, action.currentImplicitModelStack.size(), "Implicit model stack should remain unchanged when models do not match");
        assertSame(implicitModel, action.currentImplicitModelStack.peek(), "The original implicit model should still be on the stack");
        // No warnings should have been emitted.
        verify(action, never()).addWarn(anyString());
    }

    @Test
    void end_WhenStackIsEmpty_ShouldThrowEmptyStackException() {
        // GIVEN: no model has been pushed onto the internal stack.
        // WHEN / THEN
        assertThrows(EmptyStackException.class, () -> action.end(interpretationContext, "anyElement"), "Calling end() with an empty internal stack must throw EmptyStackException");
    }

    @Test
    void end_WhenPopModelReturnsNull_ShouldLogErrorAndLeaveStackIntact() throws ActionException {
        // GIVEN
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        action.currentImplicitModelStack.push(implicitModel);
        // mismatch with null
        when(interpretationContext.popModel()).thenReturn(null);
        // WHEN
        action.end(interpretationContext, "anyElement");
        // THEN
        verify(action, times(1)).addError(contains("null"));
        assertEquals(1, action.currentImplicitModelStack.size(), "Stack must remain unchanged when popModel() returns null");
        verify(action, never()).addWarn(anyString());
        verify(parentModel, never()).addSubModel(any());
    }

    @Test
    void end_WhenParentModelIsSameAsImplicitModel_ShouldAddSubModelAndPopStack() throws ActionException {
        // GIVEN
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        action.currentImplicitModelStack.push(implicitModel);
        when(interpretationContext.popModel()).thenReturn(implicitModel);
        // The parent model returned by peekModel() is the same instance.
        when(interpretationContext.peekModel()).thenReturn(implicitModel);
        // WHEN
        action.end(interpretationContext, "anyElement");
        // THEN
        verify(implicitModel, times(1)).addSubModel(implicitModel);
        assertTrue(action.currentImplicitModelStack.isEmpty(), "Stack should be empty after successful end()");
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
    }

    @Test
    void end_MultipleNestedImplicitModels_ShouldUnwindStackCorrectly() throws ActionException {
        // GIVEN: two nested implicit models – parent A (bottom) and child B (top)
        ImplicitModel parentModelA = mock(ImplicitModel.class);
        ImplicitModel childModelB = mock(ImplicitModel.class);
        action.currentImplicitModelStack.push(parentModelA);
        // child on top
        action.currentImplicitModelStack.push(childModelB);
        // Configure the interpretation context for two sequential calls.
        when(interpretationContext.popModel()).thenReturn(// first end()
        childModelB).thenReturn(// second end()
        parentModelA);
        when(interpretationContext.peekModel()).thenReturn(// first end() sees parent
        parentModelA).thenReturn(// second end() has no parent
        null);
        // ---- first end() -------------------------------------------------
        action.end(interpretationContext, "anyElement");
        // Verify child added to parent and stack now contains only the parent.
        verify(parentModelA, times(1)).addSubModel(childModelB);
        assertEquals(1, action.currentImplicitModelStack.size(), "After first end() only the parent model should remain on the stack");
        assertSame(parentModelA, action.currentImplicitModelStack.peek(), "Remaining model on stack should be the parent");
        // ---- second end() ------------------------------------------------
        action.end(interpretationContext, "anyElement");
        // Verify warnings for missing parent and final stack empty.
        InOrder inOrder = inOrder(action);
        inOrder.verify(action).addWarn(ErrorCodes.PARENT_MODEL_NOT_FOUND);
        inOrder.verify(action).addWarn(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION);
        assertTrue(action.currentImplicitModelStack.isEmpty(), "After second end() the internal stack must be empty");
    }

    @Test
    void end_WhenInterpretationContextIsNull_ShouldThrowNullPointerException() {
        // GIVEN: null interpretation context.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.end(null, "anyElement"), "Passing a null SaxEventInterpretationContext must result in NPE");
    }

    @Test
    void end_WhenPopModelThrowsRuntimeException_ShouldPropagateAndLeaveStackIntact() {
        // GIVEN
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        action.currentImplicitModelStack.push(implicitModel);
        when(interpretationContext.popModel()).thenThrow(new IllegalStateException("pop failed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.end(interpretationContext, "anyElement"));
        assertEquals("pop failed", ex.getMessage());
        // Stack must stay unchanged because the method never reaches the pop().
        assertEquals(1, action.currentImplicitModelStack.size(), "Stack should remain unchanged when popModel() throws");
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
    }

    @Test
    void end_WhenPeekModelThrowsRuntimeException_ShouldPropagateAndNotPopStack() throws ActionException {
        // GIVEN
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        action.currentImplicitModelStack.push(implicitModel);
        when(interpretationContext.popModel()).thenReturn(implicitModel);
        when(interpretationContext.peekModel()).thenThrow(new IllegalStateException("peek failed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.end(interpretationContext, "anyElement"));
        assertEquals("peek failed", ex.getMessage());
        // The stack should still contain the implicit model because the pop at the end
        // of the method was never reached.
        assertEquals(1, action.currentImplicitModelStack.size(), "Stack must remain unchanged when peekModel() throws");
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
        verify(parentModel, never()).addSubModel(any());
    }

    @Test
    void end_WhenParentAddSubModelThrowsRuntimeException_ShouldPropagateAndNotPopStack() throws ActionException {
        // GIVEN
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        action.currentImplicitModelStack.push(implicitModel);
        when(interpretationContext.popModel()).thenReturn(implicitModel);
        when(interpretationContext.peekModel()).thenReturn(parentModel);
        // Simulate parent throwing when addSubModel is invoked.
        doThrow(new IllegalArgumentException("add failed")).when(parentModel).addSubModel(implicitModel);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> action.end(interpretationContext, "anyElement"));
        assertEquals("add failed", ex.getMessage());
        // Stack must remain unchanged because the pop occurs after the addSubModel call.
        assertEquals(1, action.currentImplicitModelStack.size(), "Stack should stay intact when parent.addSubModel throws");
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
    }
}