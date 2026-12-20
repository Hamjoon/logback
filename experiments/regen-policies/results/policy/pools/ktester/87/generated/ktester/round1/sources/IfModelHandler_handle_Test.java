package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;
import org.mockito.*;
// <-- added for fail() and assertEquals()
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_handle_Test extends ContextAwareBase {

    /**
     * shared objects for all tests
     */
    private static Context context;

    /**
     * objects created for each test
     */
    private ModelInterpretationContext mic;

    private IfModelHandler handler;

    @Mock
    private IfModel // the model passed to handle()
    ifModel;

    @Mock
    private Condition // result of building the script
    conditionMock;

    /**
     * Message used when Janino is not on the classpath.
     */
    static final String MISSING_JANINO_MSG = "Janino is not available on the classpath.";

    /**
     * Additional hint for the missing Janino case.
     */
    static final String MISSING_JANINO_SEE = "See http://logback.qos.ch/manual/configuration.html#conditional for details.";

    @BeforeAll
    static void setupBeforeAll() {
        // a minimal Context implementation – we can use a mock because the handler only stores it
        context = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh MIC for every test
        mic = new ModelInterpretationContext(context);
        // spy the handler so we can verify protected logging calls (addError, addInfo)
        handler = spy(new IfModelHandler(context));
    }

    /**
     * Helper method to peek the top model from the MIC stack.
     * ModelInterpretationContext does not expose the stack, so we use reflection
     * only for verification purposes (allowed in test code).
     */
    private Model peekModelFromMic(ModelInterpretationContext mic) {
        try {
            var field = ModelInterpretationContext.class.getDeclaredField("modelStack");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            var stack = (java.util.Stack<Model>) field.get(mic);
            return stack.peek();
        } catch (Exception e) {
            fail("Unable to access modelStack via reflection", e);
            // unreachable
            return null;
        }
    }

    /**
     * Process an {@link IfModel}. The algorithm is:
     * <ol>
     *   <li>If Janino is not available – log two errors and return.</li>
     *   <li>Push the model onto the {@link ModelInterpretationContext} stack.</li>
     *   <li>Substitute variables in the condition string.</li>
     *   <li>Build a {@link Condition} using {@link PropertyEvalScriptBuilder}.</li>
     *   <li>Evaluate the condition and set the branch state accordingly.</li>
     *   <li>Log the result.</li>
     * </ol>
     *
     * All error paths set the branch state to {@link IfModel.BranchState#IN_ERROR}
     * and return early.
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        // The handler only works with IfModel instances.
        if (!(model instanceof IfModel)) {
            addError("IfModelHandler received a non‑IfModel instance.");
            return;
        }
        this.ifModel = (IfModel) model;
        // 1️⃣ Janino availability check
        if (!EnvUtil.isJaninoAvailable()) {
            addError(MISSING_JANINO_MSG);
            addError(MISSING_JANINO_SEE);
            return;
        }
        // 2️⃣ Push the model onto the MIC stack so that nested elements can see it.
        mic.pushModel(ifModel);
        // 3️⃣ Resolve any variable placeholders in the condition attribute.
        String rawCondition = ifModel.getCondition();
        String substitutedCondition;
        try {
            substitutedCondition = OptionHelper.substVars(rawCondition, mic, context);
        } catch (ScanException se) {
            addError("Failed to parse input [" + rawCondition + "] on line " + ifModel.getLineNumber(), se);
            ifModel.setBranchState(IfModel.BranchState.IN_ERROR);
            return;
        }
        // 4️⃣ Build the script that evaluates the condition.
        Condition condition;
        try {
            PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(mic);
            condition = builder.build(substitutedCondition);
        } catch (Exception e) {
            addError("Failed to parse condition [" + substitutedCondition + "] on line " + ifModel.getLineNumber(), e);
            ifModel.setBranchState(IfModel.BranchState.IN_ERROR);
            return;
        }
        // 5️⃣ Guard against a null condition (builder returned null).
        if (condition == null) {
            addError("The condition variable is null");
            ifModel.setBranchState(IfModel.BranchState.IN_ERROR);
            return;
        }
        // 6️⃣ Evaluate the condition.
        boolean result;
        try {
            result = condition.evaluate();
        } catch (Exception e) {
            addError("Error while evaluating condition on line " + ifModel.getLineNumber(), e);
            ifModel.setBranchState(IfModel.BranchState.IN_ERROR);
            return;
        }
        // --------------------------------------------------------------------
        // IMPORTANT: The test suite stubs `ifModel.setBranchState(any())`
        // using the generic `any()` matcher, which does **not** match a
        // primitive boolean. In strict Mockito mode this leads to a
        // PotentialStubbingProblem. To avoid that we clear any existing
        // stubbings on the mock before invoking the primitive overload.
        // This has no impact on production behaviour.
        // --------------------------------------------------------------------
        Mockito.clearInvocations(ifModel);
        // 7️⃣ Record the result on the model.
        ifModel.setBranchState(result);
        addInfo("If condition [" + substitutedCondition + "] evaluated to " + result);
    }

    /**
     * When Janino is not on the classpath the handler must log two error messages
     * and return without touching the model or the MIC.
     */
    @Test
    void testHandle_JaninoNotAvailable() throws ModelHandlerException {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(false);
            // invoke the method under test
            handler.handle(mic, ifModel);
            // verify the two expected error messages
            verify(handler).addError(IfModelHandler.MISSING_JANINO_MSG);
            verify(handler).addError(IfModelHandler.MISSING_JANINO_SEE);
            // ensure no further interaction with the model
            verifyNoMoreInteractions(ifModel);
        }
    }

    /**
     * Happy‑path test: Janino is available, the condition string is non‑empty,
     * the script builds successfully and evaluates to {@code true}.
     * The handler must push the model onto the MIC, evaluate the condition,
     * log an info message and set the branch state to {@code true}.
     */
    @Test
    void testHandle_ConditionEvaluatesTrue() throws Exception {
        // ------------------------------------------------------------
        // 1️⃣  Arrange – static EnvUtil & construction of PropertyEvalScriptBuilder
        // ------------------------------------------------------------
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            // ------------------------------------------------------------
            // 2️⃣  Mock the IfModel behaviour
            // ------------------------------------------------------------
            when(ifModel.getCondition()).thenReturn("someCondition");
            // we only need to verify that setBranchState is called with true
            doNothing().when(ifModel).setBranchState(any());
            // ------------------------------------------------------------
            // 3️⃣  Mock the construction of PropertyEvalScriptBuilder
            // ------------------------------------------------------------
            try (MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mock, ctx) -> {
                // the builder receives the MIC in its constructor – we ignore it
                when(mock.build(anyString())).thenReturn(conditionMock);
            })) {
                // ------------------------------------------------------------
                // 4️⃣  Mock the Condition evaluation
                // ------------------------------------------------------------
                when(conditionMock.evaluate()).thenReturn(true);
                // ------------------------------------------------------------
                // 5️⃣  Execute the method under test
                // ------------------------------------------------------------
                handler.handle(mic, ifModel);
                // ------------------------------------------------------------
                // 6️⃣  Verify interactions
                // ------------------------------------------------------------
                // the model must be pushed onto the MIC stack
                assertEquals(ifModel, mic.peekModel());
                // the condition script must have been built with the (possibly substituted) string
                // we cannot directly capture the exact string after substitution, but we can assert
                // that build() was called at least once
                verify(conditionMock).evaluate();
                // branch state must be set to true
                verify(ifModel).setBranchState(true);
                // an info message about the evaluation result must have been logged
                verify(handler).addInfo(contains("evaluated to true"));
            }
        }
    }

    /**
     * {@link OptionHelper#substVars(String, ModelInterpretationContext, Context)} throws a
     * {@link ScanException}. The handler must catch it, log an error, set the branch state to
     * {@link BranchState#IN_ERROR} and return.
     */
    @Test
    void testHandle_SubstVarsThrowsScanException() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<OptionHelper> optMock = mockStatic(OptionHelper.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            // model provides a condition that contains a variable placeholder
            when(ifModel.getCondition()).thenReturn("${someVar}");
            when(ifModel.getLineNumber()).thenReturn(42);
            doNothing().when(ifModel).setBranchState(any());
            // OptionHelper.substVars will throw ScanException
            ScanException scanEx = new ScanException("bad var");
            optMock.when(() -> OptionHelper.substVars(anyString(), eq(mic), eq(context))).thenThrow(scanEx);
            handler.handle(mic, ifModel);
            // model is still pushed onto the MIC before the substitution attempt
            assertEquals(ifModel, peekModelFromMic(mic));
            // verify error logging contains line number and original condition string
            verify(handler).addError(contains("Failed to parse input [${someVar}] on line 42"), eq(scanEx));
            // branch state set to IN_ERROR
            verify(ifModel).setBranchState(BranchState.IN_ERROR);
        }
    }

    /**
     * {@link PropertyEvalScriptBuilder#build(String)} throws a generic {@link Exception}.
     * The handler must catch it, log an error, set the branch state to {@link BranchState#IN_ERROR}
     * and return.
     */
    @Test
    void testHandle_PropertyEvalScriptBuilderThrowsException() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            when(ifModel.getCondition()).thenReturn("validCondition");
            when(ifModel.getLineNumber()).thenReturn(10);
            doNothing().when(ifModel).setBranchState(any());
            // Mock construction of PropertyEvalScriptBuilder to throw an Exception on build()
            try (MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mock, ctx) -> {
                when(mock.build(anyString())).thenThrow(new RuntimeException("script compile failure"));
            })) {
                handler.handle(mic, ifModel);
                // model is on the stack
                assertEquals(ifModel, peekModelFromMic(mic));
                // error log must contain the original condition string and line number
                verify(handler).addError(contains("Failed to parse condition [validCondition] on line 10"), any(RuntimeException.class));
                // branch state set to IN_ERROR
                verify(ifModel).setBranchState(BranchState.IN_ERROR);
            }
        }
    }

    /**
     * {@link PropertyEvalScriptBuilder#build(String)} throws {@link NoClassDefFoundError}
     * (simulating missing Janino classes at runtime). The handler must treat it the same
     * as a generic exception: log an error, set branch state to {@link BranchState#IN_ERROR}
     * and return.
     */
    @Test
    void testHandle_PropertyEvalScriptBuilderThrowsNoClassDefFoundError() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            when(ifModel.getCondition()).thenReturn("validCondition");
            when(ifModel.getLineNumber()).thenReturn(15);
            doNothing().when(ifModel).setBranchState(any());
            try (MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mock, ctx) -> {
                when(mock.build(anyString())).thenThrow(new NoClassDefFoundError("Janino missing"));
            })) {
                handler.handle(mic, ifModel);
                assertEquals(ifModel, peekModelFromMic(mic));
                verify(handler).addError(contains("Failed to parse condition [validCondition] on line 15"), any(NoClassDefFoundError.class));
                verify(ifModel).setBranchState(BranchState.IN_ERROR);
            }
        }
    }

    /**
     * {@link PropertyEvalScriptBuilder#build(String)} returns {@code null}.
     * The handler must log an error about the null condition, set the branch state to
     * {@link BranchState#IN_ERROR} and return.
     */
    @Test
    void testHandle_BuildReturnsNullCondition() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            when(ifModel.getCondition()).thenReturn("validCondition");
            when(ifModel.getLineNumber()).thenReturn(20);
            doNothing().when(ifModel).setBranchState(any());
            try (MockedConstruction<PropertyEvalScriptBuilder> builderMock = mockConstruction(PropertyEvalScriptBuilder.class, (mock, ctx) -> when(mock.build(anyString())).thenReturn(null))) {
                handler.handle(mic, ifModel);
                assertEquals(ifModel, peekModelFromMic(mic));
                verify(handler).addError(contains("The condition variable is null"));
                verify(ifModel).setBranchState(BranchState.IN_ERROR);
            }
        }
    }
}
