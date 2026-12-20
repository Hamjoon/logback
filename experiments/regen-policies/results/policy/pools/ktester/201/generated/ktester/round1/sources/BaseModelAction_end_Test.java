package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_end_Test {

    // -----------------------------------------------------------------------
    @Mock
    SaxEventInterpretationContext context;

    @Mock
    Model parentModel;

    @Mock
    Model currentModel;

    @Mock
    Model // used to simulate a mismatching model on the stack
    otherModel;

    // the real instance
    TestModelAction action;

    // a Mockito spy to verify protected addWarn calls
    TestModelAction spyAction;

    /**
     * Minimal concrete implementation of the abstract {@link BaseModelAction}.
     */
    static class TestModelAction extends BaseModelAction {

        @Override
        public void begin(SaxEventInterpretationContext saxEventInterpretationContext, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op for the test
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            // no‑op for the test
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, org.xml.sax.Attributes attributes) {
            // not needed for these tests
            return null;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) {
            // not needed for these tests
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh action and a spy around it for each test
        action = new TestModelAction();
        spyAction = spy(action);
        // Initialise the package‑private fields directly (test class is in the same package)
        spyAction.parentModel = null;
        spyAction.currentModel = null;
        spyAction.inError = false;
        // Reset mocks – MockitoExtension already does this, but we keep it explicit
        reset(context, parentModel, currentModel, otherModel);
    }

    @Test
    void end_ShouldReturnImmediatelyWhenInError() throws ActionException {
        // GIVEN
        spyAction.inError = true;
        // WHEN
        spyAction.end(context, "anyElement");
        // THEN
        // No interaction with the context or any model should have happened
        verifyNoInteractions(context, parentModel, currentModel, otherModel);
        // addWarn must not be called
        verify(spyAction, never()).addWarn(anyString());
    }

    @Test
    void end_ShouldLogWarningsWhenTopModelDiffersFromCurrentModel() throws ActionException {
        // GIVEN
        spyAction.inError = false;
        spyAction.currentModel = currentModel;
        when(context.peekModel()).thenReturn(otherModel);
        // make idString() return a predictable value for verification
        when(currentModel.idString()).thenReturn("CurrentModelId");
        // WHEN
        spyAction.end(context, "testElement");
        // THEN
        // Two warnings are expected (as per the implementation)
        verify(spyAction, times(2)).addWarn(anyString());
        // Verify that the warning contains the expected identifiers
        verify(spyAction).addWarn(contains("CurrentModelId"));
        verify(spyAction).addWarn(contains("This is wholly unexpected."));
        // No parent model handling should have been performed
        verifyNoInteractions(parentModel);
        verify(context, never()).popModel();
    }

    @Test
    void end_WithParentModel_ShouldAddSubModelAndPopWhenNoMismatch() throws ActionException {
        // GIVEN
        spyAction.inError = false;
        spyAction.parentModel = parentModel;
        spyAction.currentModel = currentModel;
        // matching model – no warnings
        when(context.peekModel()).thenReturn(currentModel);
        // WHEN
        spyAction.end(context, "someElement");
        // THEN
        // Verify parentModel.addSubModel was called with the current model
        verify(parentModel, times(1)).addSubModel(currentModel);
        // Verify the context popped the model
        verify(context, times(1)).popModel();
        // No warnings should have been emitted
        verify(spyAction, never()).addWarn(anyString());
    }

    @Test
    void end_WithParentModel_AndMismatchingTopModel_ShouldBothWarnAndHandleParent() throws ActionException {
        // GIVEN
        spyAction.inError = false;
        spyAction.parentModel = parentModel;
        spyAction.currentModel = currentModel;
        // mismatching model
        when(context.peekModel()).thenReturn(otherModel);
        when(currentModel.idString()).thenReturn("CurrentModelId");
        // WHEN
        spyAction.end(context, "elem");
        // THEN
        // Warnings are emitted
        verify(spyAction, times(2)).addWarn(anyString());
        // Parent handling still occurs because parentModel is not null
        verify(parentModel, times(1)).addSubModel(currentModel);
        verify(context, times(1)).popModel();
    }

    @Test
    void end_NormalFlowWithoutParentModel_NoWarningsAndNoPop() throws ActionException {
        // GIVEN
        spyAction.inError = false;
        // explicit for readability
        spyAction.parentModel = null;
        spyAction.currentModel = currentModel;
        // matching model
        when(context.peekModel()).thenReturn(currentModel);
        // WHEN
        spyAction.end(context, "someElement");
        // THEN
        // No warnings
        verify(spyAction, never()).addWarn(anyString());
        // No interaction with parentModel (it's null) and no pop
        verifyNoInteractions(parentModel);
        verify(context, never()).popModel();
    }

    @Test
    void end_NoOperationWhenBothParentAndCurrentAreNull() throws ActionException {
        // GIVEN
        spyAction.inError = false;
        spyAction.parentModel = null;
        spyAction.currentModel = null;
        // stack empty
        when(context.peekModel()).thenReturn(null);
        // WHEN
        spyAction.end(context, "nullModels");
        // THEN
        // No warnings should be emitted
        verify(spyAction, never()).addWarn(anyString());
        // No interaction with parentModel (null) and no popModel call
        verifyNoInteractions(parentModel);
        verify(context, never()).popModel();
    }

    @Test
    void end_NullContext_ShouldThrowNullPointerException() {
        // GIVEN
        spyAction.inError = false;
        // any non‑null value; not used because NPE occurs earlier
        spyAction.currentModel = currentModel;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> spyAction.end(null, "anyName"));
    }

    @Test
    void end_CurrentModelNullWithMismatchingPeek_ShouldThrowNullPointerException() {
        // GIVEN
        spyAction.inError = false;
        // deliberately null
        spyAction.currentModel = null;
        // mismatching model triggers warning path
        when(context.peekModel()).thenReturn(otherModel);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> spyAction.end(context, "element"));
    }

    @Test
    void end_ParentAddSubModelThrowsRuntimeException_Propagates() {
        // GIVEN
        spyAction.inError = false;
        spyAction.parentModel = parentModel;
        spyAction.currentModel = currentModel;
        // matching model – no warnings
        when(context.peekModel()).thenReturn(currentModel);
        doThrow(new RuntimeException("boom")).when(parentModel).addSubModel(currentModel);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAction.end(context, "element"));
        assertEquals("boom", ex.getMessage());
        // Verify that popModel was never reached because the exception aborts the method
        verify(context, never()).popModel();
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest
    @ValueSource(strings = { "elemA", "elemB", "elemC" })
    void end_WithParentModel_MultipleNames(String elementName) throws ActionException {
        // GIVEN
        spyAction.inError = false;
        spyAction.parentModel = parentModel;
        spyAction.currentModel = currentModel;
        when(context.peekModel()).thenReturn(currentModel);
        // WHEN
        spyAction.end(context, elementName);
        // THEN
        verify(parentModel, times(1)).addSubModel(currentModel);
        verify(context, times(1)).popModel();
        verify(spyAction, never()).addWarn(anyString());
        // reset interactions for the next iteration
        reset(parentModel, context);
    }
}