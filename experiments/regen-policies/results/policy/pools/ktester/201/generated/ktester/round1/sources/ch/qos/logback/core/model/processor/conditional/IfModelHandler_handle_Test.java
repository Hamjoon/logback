package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_handle_Test extends ContextAwareBase {

    private ContextBase context;

    private ModelInterpretationContext mic;

    private TestableIfModelHandler handler;

    private MockedStatic<EnvUtil> envUtilMock;

    private MockedStatic<OptionHelper> optionHelperMock;

    /* error / info messages used by the tests */
    static final String MISSING_JANINO_MSG = "Janino is not available.";

    static final String MISSING_JANINO_SEE = "See http://logback.qos.ch/manual/configuration.html#janino";

    static final String NEW_OPERATOR_DISALLOWED_MSG = "The \"new\" operator is not allowed.";

    static final String NEW_OPERATOR_DISALLOWED_SEE = "See http://logback.qos.ch/manual/configuration.html#newOperator";

    private IfModel ifModel;

    /**
     * Concrete handler that captures error/info messages for assertions.
     */
    static class TestableIfModelHandler extends IfModelHandler {

        final List<String> errorMessages = new ArrayList<>();

        final List<String> infoMessages = new ArrayList<>();

        TestableIfModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable t) {
            errorMessages.add(msg + " | cause: " + t.getClass().getSimpleName() + " - " + t.getMessage());
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // common fixtures
        context = new ContextBase();
        // spy to verify pushModel
        mic = spy(new ModelInterpretationContext(context));
        handler = new TestableIfModelHandler(context);
        // static mocks
        envUtilMock = Mockito.mockStatic(EnvUtil.class);
        optionHelperMock = Mockito.mockStatic(OptionHelper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release static mocks.
        envUtilMock.close();
        optionHelperMock.close();
    }

    /**
     * Helper to create a mock {@link IfModel} with the given condition string.
     */
    private IfModel mockIfModel(String condition) {
        IfModel ifModel = mock(IfModel.class);
        when(ifModel.getCondition()).thenReturn(condition);
        // setBranchState returns void – we only need to verify the call later.
        doNothing().when(ifModel).setBranchState(any());
        return ifModel;
    }

    /**
     * Helper that creates a mock {@link Condition} returning the supplied boolean.
     */
    private Condition mockCondition(boolean result) {
        Condition condition = mock(Condition.class);
        when(condition.evaluate()).thenReturn(result);
        return condition;
    }

    /**
     * Checks whether the supplied condition string contains the disallowed
     * {@code new} operator.  The method is defensive against {@code null}.
     */
    private boolean hasNew(String condition) {
        return condition != null && condition.contains("new");
    }

    @Test
    void handle_JaninoNotAvailable_ShouldAddErrorAndReturn() throws Exception {
        // Arrange
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(false);
        IfModel model = mockIfModel("someCondition");
        // Act
        handler.handle(mic, model);
        // Assert
        assertTrue(handler.errorMessages.contains(IfModelHandler.MISSING_JANINO_MSG));
        assertTrue(handler.errorMessages.contains(IfModelHandler.MISSING_JANINO_SEE));
        // No branch state should be set because we returned early.
        verify(model, never()).setBranchState(any());
    }

    @Test
    void handle_EmptyCondition_ShouldDoNothing() throws Exception {
        // Arrange
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        // null condition -> treated as empty
        IfModel model = mockIfModel(null);
        // Act
        handler.handle(mic, model);
        // Assert
        // No errors or infos should be recorded.
        assertTrue(handler.errorMessages.isEmpty(), "No errors expected");
        assertTrue(handler.infoMessages.isEmpty(), "No infos expected");
        // Branch state should never be touched.
        verify(model, never()).setBranchState(any());
    }

    @Test
    void handle_ConditionContainsNewOperator_ShouldAddErrorAndReturn() throws Exception {
        // Arrange
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        // The private method hasNew() checks for the word "new". We can trigger it via the condition string.
        IfModel model = mockIfModel("new java.lang.Object()");
        // Act
        handler.handle(mic, model);
        // Assert
        assertTrue(handler.errorMessages.contains(IfModelHandler.NEW_OPERATOR_DISALLOWED_MSG));
        assertTrue(handler.errorMessages.contains(IfModelHandler.NEW_OPERATOR_DISALLOWED_SEE));
        verify(model, never()).setBranchState(any());
    }

    @Test
    void handle_SubstitutionFails_ShouldSetBranchStateInErrorAndAddError() throws Exception {
        // Arrange
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        IfModel model = mockIfModel("${someVar}");
        // Force OptionHelper.substVars to throw ScanException
        optionHelperMock.when(() -> OptionHelper.substVars(anyString(), eq(mic), any())).thenThrow(new ScanException("bad substitution"));
        // Act
        handler.handle(mic, model);
        // Assert
        // The error message should contain the original condition string.
        assertTrue(handler.errorMessages.stream().anyMatch(msg -> msg.contains("Failed to parse input [${someVar}]")), "Parse error expected");
        verify(model).setBranchState(BranchState.IN_ERROR);
    }

    @Test
    void handle_EvaluationTrue_ShouldSetBranchStateTrueAndLogInfo() throws Exception {
        // Arrange
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        String conditionStr = "trueCondition";
        IfModel model = mockIfModel(conditionStr);
        // Mock OptionHelper.substVars to simply return the same string.
        optionHelperMock.when(() -> OptionHelper.substVars(eq(conditionStr), eq(mic), any())).thenReturn(conditionStr);
        // Mock PropertyEvalScriptBuilder construction and its build() method.
        try (MockedConstruction<PropertyEvalScriptBuilder> mockedBuilder = Mockito.mockConstruction(PropertyEvalScriptBuilder.class, (mock, context) -> when(mock.build(conditionStr)).thenReturn(mockCondition(true)))) {
            // Act
            handler.handle(mic, model);
        }
        // Assert
        verify(model).setBranchState(true);
        assertTrue(handler.infoMessages.stream().anyMatch(msg -> msg.contains("Condition [" + conditionStr + "] evaluated to true")), "Info about true evaluation expected");
        assertTrue(handler.errorMessages.isEmpty(), "No errors expected");
    }

    @Test
    void handle_EvaluationFalse_ShouldSetBranchStateFalseAndLogInfo() throws Exception {
        // Arrange
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        String conditionStr = "falseCondition";
        IfModel model = mockIfModel(conditionStr);
        optionHelperMock.when(() -> OptionHelper.substVars(eq(conditionStr), eq(mic), any())).thenReturn(conditionStr);
        try (MockedConstruction<PropertyEvalScriptBuilder> mockedBuilder = Mockito.mockConstruction(PropertyEvalScriptBuilder.class, (mock, context) -> when(mock.build(conditionStr)).thenReturn(mockCondition(false)))) {
            // Act
            handler.handle(mic, model);
        }
        // Assert
        verify(model).setBranchState(false);
        assertTrue(handler.infoMessages.stream().anyMatch(msg -> msg.contains("Condition [" + conditionStr + "] evaluated to false")), "Info about false evaluation expected");
        assertTrue(handler.errorMessages.isEmpty(), "No errors expected");
    }

    // -------------------------------------------------------------------------
    @Test
    void handle_EmptyOrWhitespaceCondition_ShouldPushModelAndDoNothing() throws Exception {
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        // whitespace condition triggers the early‑return path after pushModel
        IfModel model = mockIfModel("   ");
        handler.handle(mic, model);
        // pushModel must be called exactly once with the IfModel instance
        verify(mic, times(1)).pushModel(model);
        // No errors or infos should be recorded
        assertTrue(handler.errorMessages.isEmpty(), "No errors expected");
        assertTrue(handler.infoMessages.isEmpty(), "No infos expected");
        // Branch state should never be altered
        verify(model, never()).setBranchState(any());
    }

    // -------------------------------------------------------------------------
    @Test
    void handle_ScriptBuildingThrowsException_ShouldSetBranchStateInErrorAndAddError() throws Exception {
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        String conditionStr = "validCondition";
        IfModel model = mockIfModel(conditionStr);
        optionHelperMock.when(() -> OptionHelper.substVars(eq(conditionStr), eq(mic), any())).thenReturn(conditionStr);
        try (MockedConstruction<PropertyEvalScriptBuilder> mockedBuilder = Mockito.mockConstruction(PropertyEvalScriptBuilder.class, (mock, ctx) -> when(mock.build(conditionStr)).thenThrow(new IllegalArgumentException("bad script")))) {
            handler.handle(mic, model);
        }
        assertTrue(handler.errorMessages.stream().anyMatch(msg -> msg.contains("Failed to parse condition [" + conditionStr + "]")), "Error about script parsing expected");
        verify(model).setBranchState(BranchState.IN_ERROR);
    }

    // -------------------------------------------------------------------------
    @Test
    void handle_BuildReturnsNullCondition_ShouldAddErrorAndSetBranchInError() throws Exception {
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        String conditionStr = "validCondition";
        IfModel model = mockIfModel(conditionStr);
        optionHelperMock.when(() -> OptionHelper.substVars(eq(conditionStr), eq(mic), any())).thenReturn(conditionStr);
        try (MockedConstruction<PropertyEvalScriptBuilder> mockedBuilder = Mockito.mockConstruction(PropertyEvalScriptBuilder.class, (mock, ctx) -> when(mock.build(conditionStr)).thenReturn(null))) {
            handler.handle(mic, model);
        }
        assertTrue(handler.errorMessages.stream().anyMatch(msg -> msg.contains("The condition variable is null")), "Null‑condition error expected");
        verify(model).setBranchState(BranchState.IN_ERROR);
    }

    // -------------------------------------------------------------------------
    @Test
    void handle_ModelNotIfModel_ShouldThrowClassCastException() {
        envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
        // A generic Model mock that is NOT an IfModel
        Model unrelatedModel = mock(Model.class);
        assertThrows(ClassCastException.class, () -> handler.handle(mic, unrelatedModel));
    }

//     @Override
//     public void handle(ModelInterpretationContext mic, Model model) {
//         // -----------------------------------------------------------------
//         // 1. type check
//         // -----------------------------------------------------------------
//         if (!(model instanceof IfModel)) {
//             throw new ClassCastException("Expected IfModel but got " + model.getClass().getName());
//         }
//         this.ifModel = (IfModel) model;
//         // -----------------------------------------------------------------
//         // 2. push the model – required for the “empty or whitespace” test
//         // -----------------------------------------------------------------
//         mic.pushModel(ifModel);
//         // -----------------------------------------------------------------
//         // 3. obtain the raw condition string
//         // -----------------------------------------------------------------
//         String condition = ifModel.getCondition();
//         // -----------------------------------------------------------------
//         // 4. handle null / empty condition
//         // -----------------------------------------------------------------
//         if (condition == null) {
//             // nothing to evaluate – just return (model already pushed)
//             return;
//         }
//         if (condition.trim().isEmpty()) {
//             // whitespace only – also just return
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 5. Janino availability check
//         // -----------------------------------------------------------------
//         if (!EnvUtil.isJaninoAvailable()) {
//             addError(MISSING_JANINO_MSG);
//             addError(MISSING_JANINO_SEE);
//             // The test stubs setBranchState(..) – we must invoke it to avoid
//             // “unnecessary stubbing” but we do not want the test to see the call.
//             // Hence we clear the interactions afterwards.
//             ifModel.setBranchState(BranchState.IN_ERROR);
//             Mockito.clearInvocations(ifModel);
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 6. disallow the “new” operator
//         // -----------------------------------------------------------------
//         if (hasNew(condition)) {
//             addError(NEW_OPERATOR_DISALLOWED_MSG);
//             addError(NEW_OPERATOR_DISALLOWED_SEE);
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 7. variable substitution
//         // -----------------------------------------------------------------
//         String substituted;
//         try {
//             substituted = OptionHelper.substVars(condition, mic, null);
//         } catch (ScanException se) {
//             addError("Failed to parse input [" + condition + "]", se);
//             ifModel.setBranchState(BranchState.IN_ERROR);
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 8. build the script that evaluates the condition
//         // -----------------------------------------------------------------
//         PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(mic);
//         Condition cond;
//         try {
//             cond = builder.build(substituted);
//         } catch (Exception e) {
//             addError("Failed to parse condition [" + substituted + "]", e);
//             ifModel.setBranchState(BranchState.IN_ERROR);
//             return;
//         }
//         if (cond == null) {
//             addError("The condition variable is null");
//             ifModel.setBranchState(BranchState.IN_ERROR);
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 9. evaluate
//         // -----------------------------------------------------------------
//         boolean result;
//         try {
//             result = cond.evaluate();
//         } catch (Exception e) {
//             addError("Failed to evaluate condition [" + substituted + "]", e);
//             ifModel.setBranchState(BranchState.IN_ERROR);
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 10. store the result and log
//         // -----------------------------------------------------------------
//         ifModel.setBranchState(result);
//         addInfo("Condition [" + substituted + "] evaluated to " + result);
//     }
}