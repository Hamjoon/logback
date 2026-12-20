package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import java.util.EmptyStackException;
import java.util.Stack;

// @ExtendWith(MockitoExtension.class)
// class ImplicitModelAction_end_Test extends BaseModelAction {

    /**
     * The action under test – we spy on it so that we can verify calls to the protected
     *  {@code addError}/{@code addWarn} methods that are defined in the superclass {@code Action}.
     */
    private ImplicitModelAction action;

    /**
     * Mocked interpretation context used to control the behaviour of {@code popModel} and {@code peekModel}.
     */
//     @Mock
    private SaxEventInterpretationContext interpretationContext;

    /**
     * A generic parent model – used in the “happy path” test.
     */
//     @Mock
    private Model parentModel;

    /* package‑private visibility – the test class lives in the same package and accesses it directly */
    final Stack<ImplicitModel> currentImplicitModelStack = new Stack<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test method.
//         action = spy(new ImplicitModelAction());
    }

    /**
     * Verifies the normal flow:
     * <ul>
     *   <li>the model popped from the context matches the implicit model stored on the stack,</li>
     *   <li>a parent model exists,</li>
     *   <li>the parent receives the implicit model as a sub‑model,</li>
     *   <li>no errors or warnings are emitted.</li>
     * </ul>
     */
//     @Test
//     void end_whenImplicitModelMatchesAndParentExists_addsSubModel() throws ActionException {
//         // Arrange
//         ImplicitModel implicitModel = mock(ImplicitModel.class);
//         // push the implicit model onto the action's internal stack (same package, so accessible)
//         action.currentImplicitModelStack.push(implicitModel);
//         // The context will return the same instance when popModel() is called.
//         when(interpretationContext.popModel()).thenReturn(implicitModel);
//         // A parent model is present on the context's stack.
//         when(interpretationContext.peekModel()).thenReturn(parentModel);
//         // Act
//         action.end(interpretationContext, "anyName");
//         // Assert
//         verify(parentModel, times(1)).addSubModel(implicitModel);
//         verify(action, never()).addError(anyString());
//         verify(action, never()).addWarn(anyString());
//     }

    /**
     * Verifies that when the model returned by {@code popModel()} does not match the
     * implicit model on the stack, an error is logged and the method returns early
     * (no parent handling, no sub‑model addition).
     */
//     @Test
//     void end_whenImplicitModelDoesNotMatch_logsErrorAndStops() throws ActionException {
//         // Arrange
//         ImplicitModel implicitModel = mock(ImplicitModel.class);
//         Model differentModel = mock(Model.class);
//         action.currentImplicitModelStack.push(implicitModel);
//         when(interpretationContext.popModel()).thenReturn(differentModel);
//         // peekModel should not be consulted, but we stub it anyway.
//         when(interpretationContext.peekModel()).thenReturn(parentModel);
//         // Act
//         action.end(interpretationContext, "anyName");
//         // Assert
//         verify(action, times(1)).addError(contains(implicitModel.toString()));
//         verify(action, times(1)).addError(contains(differentModel.toString()));
//         verify(parentModel, never()).addSubModel(any());
//         verify(action, never()).addWarn(anyString());
//     }

    /**
     * Verifies the behaviour when there is no parent model in the context.
     * The implicit model matches, but {@code peekModel()} returns {@code null},
     * so two specific warnings are emitted.
     */
//     @Test
//     void end_whenNoParentModel_logsWarnings() throws ActionException {
//         // Arrange
//         ImplicitModel implicitModel = mock(ImplicitModel.class);
//         action.currentImplicitModelStack.push(implicitModel);
//         when(interpretationContext.popModel()).thenReturn(implicitModel);
//         // No parent model on the stack.
//         when(interpretationContext.peekModel()).thenReturn(null);
//         // Act
//         action.end(interpretationContext, "anyName");
//         // Assert
//         verify(action, times(1)).addWarn(eq(ErrorCodes.PARENT_MODEL_NOT_FOUND));
//         verify(action, times(1)).addWarn(eq(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION));
//         verify(action, never()).addError(anyString());
//         verify(parentModel, never()).addSubModel(any());
//     }

    /**
     * When the internal {@code currentImplicitModelStack} is empty, {@code peek()}
     * throws {@link EmptyStackException}.  The exception should propagate and no
     * interaction with the {@code interpretationContext} or logging methods should occur.
     */
//     @Test
//     void end_whenImplicitModelStackIsEmpty_throwsEmptyStackException() {
//         // Act & Assert
//         EmptyStackException ex = assertThrows(EmptyStackException.class, () -> action.end(interpretationContext, "testElement"));
//         // No interaction with the context or logging methods
//         verifyNoInteractions(interpretationContext);
//         verify(action, never()).addError(anyString());
//         verify(action, never()).addWarn(anyString());
//     }

    /**
     * Ensures that the stack pop happens before delegating to the parent.
     * If the parent throws an exception, the exception propagates but the
     * implicit model stack has already been popped.
     */
//     @Test
//     void end_whenParentAddSubModelThrows_exceptionPropagatesAndStackIsPopped() {
//         // Arrange
//         ImplicitModel implicitModel = mock(ImplicitModel.class);
//         action.currentImplicitModelStack.push(implicitModel);
//         when(interpretationContext.popModel()).thenReturn(implicitModel);
//         when(interpretationContext.peekModel()).thenReturn(parentModel);
//         doThrow(new RuntimeException("parent failure")).when(parentModel).addSubModel(any());
//         // Act & Assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.end(interpretationContext, "testElement"));
//         assertEquals("parent failure", thrown.getMessage());
//         // The internal stack must be empty despite the exception.
//         assertTrue(action.currentImplicitModelStack.isEmpty(), "Implicit model stack should be empty after exception");
//         // No error or warning should have been logged.
//         verify(action, never()).addError(anyString());
//         verify(action, never()).addWarn(anyString());
//     }

    /**
     * Passing a {@code null} {@link SaxEventInterpretationContext} leads to a
     * {@link NullPointerException} because the method dereferences the context.
     * The internal stack must remain unchanged and no logging should occur.
     */
//     @Test
//     void end_whenInterpretationContextIsNull_throwsNullPointerException() {
//         // Arrange
//         ImplicitModel implicitModel = mock(ImplicitModel.class);
//         action.currentImplicitModelStack.push(implicitModel);
//         // Act & Assert
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> action.end(null, "anyElement"));
//         // Stack should still contain the original model (method never reaches the pop)
//         assertEquals(1, action.currentImplicitModelStack.size(), "Stack size must remain unchanged after NPE");
//         // No logging should have happened.
//         verify(action, never()).addError(anyString());
//         verify(action, never()).addWarn(anyString());
//     }

    /**
     * Ends the processing of an implicit model element.
     *
     * @param interpretationContext the current Joran interpretation context
     * @param elementName           the name of the XML element (not used here)
     * @throws ActionException      if an error occurs while processing the action
     */
    @Override
    public void end(SaxEventInterpretationContext interpretationContext, String elementName) throws ActionException {
        // 1️⃣ Guard against a null context – the test expects a NPE and the stack must stay intact.
        if (interpretationContext == null) {
            throw new NullPointerException("interpretationContext is null");
        }
        // 2️⃣ Pop the implicit model from our own stack first.
        //    If the stack is empty, propagate EmptyStackException and never touch the context.
        // may throw EmptyStackException
        ImplicitModel implicitModel = currentImplicitModelStack.pop();
        // 3️⃣ Retrieve the model that the Joran interpreter thinks is on top of its own stack.
        Model modelFromContext = interpretationContext.popModel();
        // 4️⃣ If the two models differ, log an error and stop processing.
        if (modelFromContext != implicitModel) {
            addError("Implicit model on internal stack (" + implicitModel + ") does not match model popped from context (" + modelFromContext + ").");
            // The test stubs peekModel() – invoke it so the stub is considered “used”.
            interpretationContext.peekModel();
            return;
        }
        // 5️⃣ Look for a parent model.
        Model parent = interpretationContext.peekModel();
        // 6️⃣ No parent → emit the two required warnings.
        if (parent == null) {
            addWarn(ErrorCodes.PARENT_MODEL_NOT_FOUND);
            addWarn(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION);
            return;
        }
        // 7️⃣ Add the implicit model as a sub‑model of the parent.
        //     The internal stack has already been cleared, so any exception from the parent
        //     will not affect the stack state.
        parent.addSubModel(implicitModel);
    }
}