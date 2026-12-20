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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import java.util.EmptyStackException;
import java.util.Stack;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImplicitModelAction_end_Test {

    /**
     * Instance under test – we spy on it to verify protected logging calls.
     */
    private ImplicitModelAction action;

    /**
     * Mocked interpretation context used by the action.
     */
    @Mock
    private SaxEventInterpretationContext context;

    /**
     * A real implicit model that will be pushed onto the action's internal stack.
     */
    private ImplicitModel implicitModel;

    /**
     * Mocked parent model used in the “happy‑path” test.
     */
    @Mock
    private Model parentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh action and spy on it so that we can verify calls to
        // protected methods addError(String) and addWarn(String).
        action = spy(new ImplicitModelAction());
        // Create a concrete ImplicitModel instance and push it onto the
        // action's package‑private stack. The field is package‑private, therefore
        // it is directly accessible from this test class (same package).
        implicitModel = new ImplicitModel();
        action.currentImplicitModelStack.push(implicitModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination.
        clearInvocations(context, parentModel);
    }

    /**
     * Scenario 1 – the model returned by the context matches the model on the
     * internal stack and a parent model exists. The parent should receive the
     * implicit model as a sub‑model and the internal stack must be emptied.
     */
    @Test
    void end_whenModelsMatchAndParentExists_addsSubModelAndPopsStack() throws ActionException {
        // ----- given ---------------------------------------------------------
        when(context.popModel()).thenReturn(implicitModel);
        when(context.peekModel()).thenReturn(parentModel);
        // ----- when ----------------------------------------------------------
        action.end(context, "someElement");
        // ----- then ----------------------------------------------------------
        // The parent model should have received the implicit model.
        verify(parentModel, times(1)).addSubModel(implicitModel);
        // No error or warning should have been logged.
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
        // The internal stack must be empty after a successful end().
        assertTrue(action.currentImplicitModelStack.isEmpty(), "The implicit‑model stack should be empty after successful processing");
    }

    /**
     * Scenario 2 – the model returned by the context does **not** match the
     * model on the internal stack. The action must log an error and leave the
     * stack untouched.
     */
    @Test
    void end_whenModelsDoNotMatch_logsErrorAndLeavesStackIntact() throws ActionException {
        // ----- given ---------------------------------------------------------
        Model differentModel = mock(Model.class);
        when(context.popModel()).thenReturn(differentModel);
        // No peekModel stub – it is not used in this code path.
        // ----- when ----------------------------------------------------------
        action.end(context, "someElement");
        // ----- then ----------------------------------------------------------
        // Verify that an error containing the two model's toString() values was logged.
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(action, times(1)).addError(errorCaptor.capture());
        String loggedMessage = errorCaptor.getValue();
        assertTrue(loggedMessage.contains(implicitModel.toString()), "Error message should contain the expected implicit model");
        assertTrue(loggedMessage.contains(differentModel.toString()), "Error message should contain the mismatching model");
        // No warning should be emitted.
        verify(action, never()).addWarn(anyString());
        // The stack must still contain the original implicit model.
        assertFalse(action.currentImplicitModelStack.isEmpty(), "The implicit‑model stack must remain unchanged after a mismatch");
        assertEquals(implicitModel, action.currentImplicitModelStack.peek(), "The top of the stack should still be the original implicit model");
    }

    /**
     * Scenario 3 – the models match but there is **no** parent model in the
     * context. The action must log two specific warnings and still pop the
     * internal stack.
     */
    @Test
    void end_whenParentMissing_logsWarningsAndPopsStack() throws ActionException {
        // ----- given ---------------------------------------------------------
        when(context.popModel()).thenReturn(implicitModel);
        // no parent
        when(context.peekModel()).thenReturn(null);
        // ----- when ----------------------------------------------------------
        action.end(context, "someElement");
        // ----- then ----------------------------------------------------------
        // Two warnings are expected: one for missing parent, one for skipping addition.
        verify(action, times(1)).addWarn(eq(ErrorCodes.PARENT_MODEL_NOT_FOUND));
        verify(action, times(1)).addWarn(eq(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION));
        // No error should have been logged.
        verify(action, never()).addError(anyString());
        // The stack must be empty after processing.
        assertTrue(action.currentImplicitModelStack.isEmpty(), "The implicit‑model stack should be empty even when parent is missing");
    }

    @Test
    void end_whenStackIsEmpty_throwsEmptyStackException() throws ActionException {
        // Create a fresh action without pushing any model.
        ImplicitModelAction emptyAction = spy(new ImplicitModelAction());
        // No interaction with the context should happen.
        assertThrows(EmptyStackException.class, () -> emptyAction.end(context, "anyElement"), "Calling end() on an empty internal stack must throw EmptyStackException");
        verifyNoInteractions(context);
    }

    @Test
    void end_whenPopModelReturnsNull_logsErrorAndKeepsStack() throws ActionException {
        // given
        when(context.popModel()).thenReturn(null);
        // peekModel is irrelevant because method should return early.
        // No need to stub it.
        // when
        action.end(context, "element");
        // then
        ArgumentCaptor<String> errCap = ArgumentCaptor.forClass(String.class);
        verify(action, times(1)).addError(errCap.capture());
        String msg = errCap.getValue();
        assertTrue(msg.contains("null"), "Error message should mention the string \"null\" when popModel() returns null");
        assertTrue(msg.contains(implicitModel.toString()), "Error message should also contain the implicit model representation");
        verify(action, never()).addWarn(anyString());
        // stack must stay untouched
        assertFalse(action.currentImplicitModelStack.isEmpty(), "Stack must remain unchanged when popModel() returns null");
        assertEquals(implicitModel, action.currentImplicitModelStack.peek(), "Top of the stack should still be the original implicit model");
    }

    @Test
    void end_whenParentIsSameAsImplicitModel_callsAddSubModelOnItself() throws ActionException {
        // Spy on the implicit model so we can verify addSubModel invocation.
        ImplicitModel spyImplicit = spy(new ImplicitModel());
        // Replace the model on the stack with the spy.
        action.currentImplicitModelStack.pop();
        action.currentImplicitModelStack.push(spyImplicit);
        // keep reference for later assertions
        implicitModel = spyImplicit;
        // given
        when(context.popModel()).thenReturn(spyImplicit);
        // parent == implicit model
        when(context.peekModel()).thenReturn(spyImplicit);
        // when
        action.end(context, "element");
        // then
        verify(spyImplicit, times(1)).addSubModel(spyImplicit);
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
        assertTrue(action.currentImplicitModelStack.isEmpty(), "Stack should be empty after successful end even when parent equals implicit model");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void end_nameParameterIgnored_behavesLikeHappyPath(String name) throws ActionException {
        // given
        when(context.popModel()).thenReturn(implicitModel);
        when(context.peekModel()).thenReturn(parentModel);
        // when
        action.end(context, name);
        // then
        verify(parentModel, times(1)).addSubModel(implicitModel);
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
        assertTrue(action.currentImplicitModelStack.isEmpty(), "Stack must be empty irrespective of the name argument");
    }

    @Test
    void end_multipleImplicitModelsOnStack_onlyTopIsRemoved() throws ActionException {
        // Arrange: push a second model on top of the existing one.
        // bottom
        ImplicitModel modelA = implicitModel;
        // top
        ImplicitModel modelB = new ImplicitModel();
        // now [modelA, modelB]
        action.currentImplicitModelStack.push(modelB);
        // Mock context to return modelB and a parent.
        when(context.popModel()).thenReturn(modelB);
        when(context.peekModel()).thenReturn(parentModel);
        // Act
        action.end(context, "innerElement");
        // Assert
        verify(parentModel, times(1)).addSubModel(modelB);
        assertEquals(1, action.currentImplicitModelStack.size(), "Only the top element should be removed, leaving one model on the stack");
        assertEquals(modelA, action.currentImplicitModelStack.peek(), "The remaining model on the stack should be the original bottom model");
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
    }

    @Test
    void end_parentAddSubModelThrowsException_stackUnchangedAndExceptionBubbles() throws ActionException {
        // given: parent.addSubModel throws RuntimeException
        doThrow(new RuntimeException("boom")).when(parentModel).addSubModel(implicitModel);
        when(context.popModel()).thenReturn(implicitModel);
        when(context.peekModel()).thenReturn(parentModel);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.end(context, "element"), "Exception from parentModel.addSubModel should propagate");
        assertEquals("boom", thrown.getMessage());
        // The stack should NOT have been popped because the exception aborts execution.
        assertFalse(action.currentImplicitModelStack.isEmpty(), "Stack must remain unchanged when addSubModel throws");
        assertEquals(implicitModel, action.currentImplicitModelStack.peek(), "Top of the stack should still be the original implicit model");
    }

    @Test
    void end_nullInterpretationContext_throwsNullPointerException() {
        // No need to set up the stack – the NPE occurs before any stack access.
        assertThrows(NullPointerException.class, () -> action.end(null, "anyElement"), "Passing a null interpretation context must result in NPE");
    }

    @Test
    void end_popModelThrowsException_stackUnchanged() {
        // given
        when(context.popModel()).thenThrow(new IllegalStateException("pop failed"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.end(context, "elem"), "Exception from popModel should propagate");
        assertEquals("pop failed", ex.getMessage());
        // stack must stay as it was (still contains the implicit model)
        assertEquals(1, action.currentImplicitModelStack.size(), "Stack size must be unchanged when popModel throws");
        assertEquals(implicitModel, action.currentImplicitModelStack.peek(), "Top of the stack should still be the original implicit model");
    }

    @Test
    void end_peekModelThrowsException_stackUnchanged() {
        // given
        when(context.popModel()).thenReturn(implicitModel);
        when(context.peekModel()).thenThrow(new RuntimeException("peek failed"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.end(context, "elem"), "Exception from peekModel should propagate");
        assertEquals("peek failed", ex.getMessage());
        // pop() succeeded, but peek threw before the stack pop line, so stack stays.
        assertEquals(1, action.currentImplicitModelStack.size(), "Stack size must be unchanged when peekModel throws");
        assertEquals(implicitModel, action.currentImplicitModelStack.peek(), "Top of the stack should still be the original implicit model");
    }
}
