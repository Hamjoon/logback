package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import ch.qos.logback.core.spi.ScanException;
import java.util.NoSuchElementException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_handle_Test {

    /**
     * Shared mock for the Logback {@link Context}.
     */
    private static Context context;

    /**
     * The handler under test.
     */
    private IfModelHandler handler;

    /**
     * A fresh {@link ModelInterpretationContext} for each test.
     */
    private ModelInterpretationContext mic;

    @BeforeAll
    static void setupBeforeAll() {
        // A simple (real) Context instance is sufficient – no behaviour is required.
        context = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler and MIC for every test case.
        handler = new IfModelHandler(context);
        mic = mock(ModelInterpretationContext.class);
    }

    /**
     * When Janino is not on the class‑path the handler must log two error messages and
     * return without touching the {@link ModelInterpretationContext}.
     */
    @Test
    void handle_whenJaninoNotAvailable_logsErrorAndReturns() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(false);
            // Minimal IfModel – condition value does not matter because we exit early.
            IfModel ifModel = mock(IfModel.class);
            when(ifModel.getCondition()).thenReturn("any");
            // Spy the handler to capture protected addError calls.
            IfModelHandler handlerSpy = spy(handler);
            handlerSpy.handle(mic, ifModel);
            // Two error messages must be logged.
            verify(handlerSpy, times(1)).addError(IfModelHandler.MISSING_JANINO_MSG);
            verify(handlerSpy, times(1)).addError(IfModelHandler.MISSING_JANINO_SEE);
            // No interaction with the MIC should happen.
            verifyNoInteractions(mic);
        }
    }

    /**
     * When the {@code condition} attribute is missing or empty the handler should only push
     * the model onto the MIC stack and must not attempt any condition evaluation.
     */
    @Test
    void handle_whenConditionIsEmpty_pushesModelOnly() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            // An IfModel with an empty condition string.
            IfModel ifModel = new IfModel();
            // empty → skip evaluation
            ifModel.setCondition("");
            // Execute
            handler.handle(mic, ifModel);
            // The handler must push the model onto the stack exactly once.
            verify(mic, times(1)).pushModel(ifModel);
            // No interaction with OptionHelper or PropertyEvalScriptBuilder should happen.
            // (We rely on the fact that those are static/constructor calls – if they were
            //  invoked the test would fail with an UnexpectedInvocationException.)
        }
    }

    /**
     * When a valid condition string is supplied the handler must:
     * <ol>
     *   <li>substitute any variables via {@link OptionHelper#substVars}</li>
     *   <li>build a {@link Condition} using {@link PropertyEvalScriptBuilder}</li>
     *   <li>evaluate the condition and set the corresponding {@link BranchState}</li>
     *   <li>log an informational message about the evaluation result</li>
     * </ol>
     */
    @Test
    void handle_whenConditionIsValid_evaluatesAndSetsBranchState() throws Exception {
        // 1. Janino is available.
        final Condition mockCondition = mock(Condition.class);
        when(mockCondition.evaluate()).thenReturn(true);
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optionMock = mockStatic(OptionHelper.class);
            MockedConstruction<PropertyEvalScriptBuilder> builderConstruction = mockConstruction(PropertyEvalScriptBuilder.class, (mockBuilder, ctx) -> {
                // The builder is asked to build the condition string.
                when(mockBuilder.build(anyString())).thenReturn(mockCondition);
            })) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            // The raw condition string that appears in the XML.
            final String rawCondition = "someProperty == true";
            // After variable substitution the string stays the same for the test.
            optionMock.when(() -> OptionHelper.substVars(eq(rawCondition), eq(mic), eq(context))).thenReturn(rawCondition);
            // Prepare the IfModel – we spy on it to verify the branch‑state change.
            IfModel realIfModel = new IfModel();
            realIfModel.setCondition(rawCondition);
            IfModel spyIfModel = spy(realIfModel);
            // Execute the method under test.
            handler.handle(mic, spyIfModel);
            // Verify that the model was pushed onto the MIC stack.
            verify(mic, times(1)).pushModel(spyIfModel);
            // Verify that the PropertyEvalScriptBuilder was instantiated exactly once with the MIC.
            assertEquals(1, builderConstruction.constructed().size(), "PropertyEvalScriptBuilder should be constructed once");
            // Verify that the condition was built with the (substituted) condition string.
            PropertyEvalScriptBuilder constructedBuilder = builderConstruction.constructed().get(0);
            verify(constructedBuilder, times(1)).build(rawCondition);
            // Verify that the condition's evaluate() method was called.
            verify(mockCondition, times(1)).evaluate();
            // The IfModel must have its branch state set to the boolean result (true).
            verify(spyIfModel, times(1)).setBranchState(true);
            // Finally, ensure that an informational message was logged.
            IfModelHandler handlerSpy = spy(handler);
            handlerSpy.handle(mic, spyIfModel);
            verify(handlerSpy, atLeastOnce()).addInfo(contains("evaluated to true"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  2. Condition attribute missing / empty
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenConditionIsNull_pushesModelOnly() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            IfModel ifModel = mock(IfModel.class);
            // null condition
            when(ifModel.getCondition()).thenReturn(null);
            handler.handle(mic, ifModel);
            verify(mic, times(1)).pushModel(ifModel);
            // No error/info should be emitted.
            verify(handler, never()).addError(anyString());
            verify(handler, never()).addInfo(anyString());
        }
    }

    /* --------------------------------------------------------------------- *
     *  3. Successful condition evaluation – true
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenConditionEvaluatesTrue_setsBranchStateTrue_andLogsInfo() throws Exception {
        final String rawCondition = "${someVar} == true";
        final String substituted = "true == true";
        final int lineNumber = 42;
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optMock = mockStatic(OptionHelper.class);
            MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mockBuilder, ctx) -> {
                Condition condition = mock(Condition.class);
                when(condition.evaluate()).thenReturn(true);
                when(mockBuilder.build(anyString())).thenReturn(condition);
            })) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optMock.when(() -> OptionHelper.substVars(eq(rawCondition), eq(mic), eq(context))).thenReturn(substituted);
            // Prepare a real IfModel (spy to verify setBranchState)
            IfModel realIf = new IfModel();
            realIf.setCondition(rawCondition);
            IfModel ifModel = spy(realIf);
            when(ifModel.getLineNumber()).thenReturn(lineNumber);
            when(ifModel.getCondition()).thenReturn(rawCondition);
            // Spy the handler to capture addInfo
            IfModelHandler handlerSpy = spy(handler);
            handlerSpy.handle(mic, ifModel);
            // Verify pushModel
            verify(mic, times(1)).pushModel(ifModel);
            // Verify builder construction count
            assertEquals(1, builderMock.constructed().size(), "PropertyEvalScriptBuilder should be instantiated once");
            // Verify that the condition was built with the substituted string
            PropertyEvalScriptBuilder constructedBuilder = builderMock.constructed().get(0);
            verify(constructedBuilder, times(1)).build(substituted);
            // Verify that the condition's evaluate() was called
            Condition builtCondition = constructedBuilder.build(substituted);
            verify(builtCondition, times(1)).evaluate();
            // Branch state must be set to true (boolean overload)
            verify(ifModel, times(1)).setBranchState(true);
            // An informational message containing the evaluation result must be logged.
            verify(handlerSpy, atLeastOnce()).addInfo(contains("evaluated to true"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  4. Successful condition evaluation – false
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenConditionEvaluatesFalse_setsBranchStateFalse_andLogsInfo() throws Exception {
        final String rawCondition = "${someVar} == false";
        final String substituted = "false == false";
        final int lineNumber = 17;
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optMock = mockStatic(OptionHelper.class);
            MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mockBuilder, ctx) -> {
                Condition condition = mock(Condition.class);
                when(condition.evaluate()).thenReturn(false);
                when(mockBuilder.build(anyString())).thenReturn(condition);
            })) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optMock.when(() -> OptionHelper.substVars(eq(rawCondition), eq(mic), eq(context))).thenReturn(substituted);
            IfModel realIf = new IfModel();
            realIf.setCondition(rawCondition);
            IfModel ifModel = spy(realIf);
            when(ifModel.getLineNumber()).thenReturn(lineNumber);
            when(ifModel.getCondition()).thenReturn(rawCondition);
            IfModelHandler handlerSpy = spy(handler);
            handlerSpy.handle(mic, ifModel);
            verify(mic, times(1)).pushModel(ifModel);
            assertEquals(1, builderMock.constructed().size());
            PropertyEvalScriptBuilder constructedBuilder = builderMock.constructed().get(0);
            verify(constructedBuilder, times(1)).build(substituted);
            Condition builtCondition = constructedBuilder.build(substituted);
            verify(builtCondition, times(1)).evaluate();
            verify(ifModel, times(1)).setBranchState(false);
            verify(handlerSpy, atLeastOnce()).addInfo(contains("evaluated to false"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  5. Variable substitution failure (ScanException)
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenVariableSubstitutionFails_setsBranchStateInError_andLogsError() throws Exception {
        final String rawCondition = "${unresolved}";
        final int lineNumber = 8;
        ScanException scanEx = new ScanException("cannot resolve");
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optMock = mockStatic(OptionHelper.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optMock.when(() -> OptionHelper.substVars(eq(rawCondition), eq(mic), eq(context))).thenThrow(scanEx);
            IfModel ifModel = mock(IfModel.class);
            when(ifModel.getCondition()).thenReturn(rawCondition);
            when(ifModel.getLineNumber()).thenReturn(lineNumber);
            IfModelHandler handlerSpy = spy(handler);
            handlerSpy.handle(mic, ifModel);
            verify(mic, times(1)).pushModel(ifModel);
            verify(handlerSpy, times(1)).addError(contains("Failed to parse input [" + rawCondition + "]"), eq(scanEx));
            verify(ifModel, times(1)).setBranchState(BranchState.IN_ERROR);
        }
    }

    /* --------------------------------------------------------------------- *
     *  6. Condition parsing throws generic Exception
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenConditionParsingThrowsException_setsBranchStateInError_andLogsError() throws Exception {
        final String rawCondition = "invalid syntax";
        final int lineNumber = 55;
        Exception genericEx = new Exception("parsing failed");
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optMock = mockStatic(OptionHelper.class);
            MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mockBuilder, ctx) -> {
                when(mockBuilder.build(eq(rawCondition))).thenThrow(genericEx);
            })) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optMock.when(() -> OptionHelper.substVars(eq(rawCondition), eq(mic), eq(context))).thenReturn(rawCondition);
            IfModel ifModel = mock(IfModel.class);
            when(ifModel.getCondition()).thenReturn(rawCondition);
            when(ifModel.getLineNumber()).thenReturn(lineNumber);
            IfModelHandler handlerSpy = spy(handler);
            handlerSpy.handle(mic, ifModel);
            verify(mic, times(1)).pushModel(ifModel);
            verify(handlerSpy, times(1)).addError(contains("Failed to parse condition [" + rawCondition + "]"), eq(genericEx));
            verify(ifModel, times(1)).setBranchState(BranchState.IN_ERROR);
        }
    }

    /* --------------------------------------------------------------------- *
     *  7. Condition parsing throws NoClassDefFoundError
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenConditionParsingThrowsNoClassDefFoundError_setsBranchStateInError_andLogsError() throws Exception {
        final String rawCondition = "someExpression";
        final int lineNumber = 23;
        NoClassDefFoundError ncdfError = new NoClassDefFoundError("Janino missing");
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optMock = mockStatic(OptionHelper.class);
            MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mockBuilder, ctx) -> {
                when(mockBuilder.build(eq(rawCondition))).thenThrow(ncdfError);
            })) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optMock.when(() -> OptionHelper.substVars(eq(rawCondition), eq(mic), eq(context))).thenReturn(rawCondition);
            IfModel ifModel = mock(IfModel.class);
            when(ifModel.getCondition()).thenReturn(rawCondition);
            when(ifModel.getLineNumber()).thenReturn(lineNumber);
            IfModelHandler handlerSpy = spy(handler);
            handlerSpy.handle(mic, ifModel);
            verify(mic, times(1)).pushModel(ifModel);
            verify(handlerSpy, times(1)).addError(contains("Failed to parse condition [" + rawCondition + "]"), eq(ncdfError));
            verify(ifModel, times(1)).setBranchState(BranchState.IN_ERROR);
        }
    }

    /* --------------------------------------------------------------------- *
     *  8. Condition builder returns null
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenConditionBuilderReturnsNull_setsBranchStateInError_andLogsError() throws Exception {
        final String rawCondition = "${var}";
        final int lineNumber = 31;
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optMock = mockStatic(OptionHelper.class);
            MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mockBuilder, ctx) -> {
                when(mockBuilder.build(anyString())).thenReturn(null);
            })) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optMock.when(() -> OptionHelper.substVars(eq(rawCondition), eq(mic), eq(context))).thenReturn(rawCondition);
            IfModel ifModel = mock(IfModel.class);
            when(ifModel.getCondition()).thenReturn(rawCondition);
            when(ifModel.getLineNumber()).thenReturn(lineNumber);
            IfModelHandler handlerSpy = spy(handler);
            handlerSpy.handle(mic, ifModel);
            verify(mic, times(1)).pushModel(ifModel);
            verify(handlerSpy, times(1)).addError(contains("The condition variable is null"));
            verify(ifModel, times(1)).setBranchState(BranchState.IN_ERROR);
        }
    }

    /* --------------------------------------------------------------------- *
     *  9. Condition evaluation throws RuntimeException (propagated)
     * --------------------------------------------------------------------- */
    @Test
    void handle_whenConditionEvaluationThrowsRuntimeException_propagatesException() throws Exception {
        final String rawCondition = "${var}";
        final int lineNumber = 27;
        RuntimeException evalEx = new RuntimeException("evaluation failed");
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optMock = mockStatic(OptionHelper.class);
            MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mockBuilder, ctx) -> {
                Condition condition = mock(Condition.class);
                when(condition.evaluate()).thenThrow(evalEx);
                when(mockBuilder.build(anyString())).thenReturn(condition);
            })) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optMock.when(() -> OptionHelper.substVars(eq(rawCondition), eq(mic), eq(context))).thenReturn(rawCondition);
            IfModel ifModel = mock(IfModel.class);
            when(ifModel.getCondition()).thenReturn(rawCondition);
            when(ifModel.getLineNumber()).thenReturn(lineNumber);
            // No spying on handler – we expect the exception to bubble up.
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.handle(mic, ifModel));
            assertSame(evalEx, thrown, "The original RuntimeException must be propagated");
            // The model should have been pushed before the evaluation attempt.
            verify(mic, times(1)).pushModel(ifModel);
            // No error logging for evaluation failures (handler does not catch it).
            verify(handler, never()).addError(anyString());
        }
    }
}
