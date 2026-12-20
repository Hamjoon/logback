package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- Arrange -------------------------------------------------------
        // Mock static EnvUtil.isJaninoAvailable() to return true
        try (MockedStatic<EnvUtil> envUtilMock = Mockito.mockStatic(EnvUtil.class);
             // Mock static OptionHelper.substVars() to return the input unchanged
             MockedStatic<OptionHelper> optionHelperMock = Mockito.mockStatic(OptionHelper.class);
             // Mock construction of PropertyEvalScriptBuilder
             MockedConstruction<PropertyEvalScriptBuilder> builderMock = Mockito.mockConstruction(
                     PropertyEvalScriptBuilder.class,
                     (mock, ctx) -> {
                         // stub the build method to return a mock Condition
                         Condition conditionMock = Mockito.mock(Condition.class);
                         Mockito.when(conditionMock.evaluate()).thenReturn(true);
                         Mockito.when(mock.build(Mockito.anyString())).thenReturn(conditionMock);
                     })) {

            envUtilMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optionHelperMock.when(() -> OptionHelper.substVars(Mockito.anyString(),
                    Mockito.any(ModelInterpretationContext.class),
                    Mockito.any(Context.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // Create a real IfModel with a non‑empty condition string
            IfModel ifModel = new IfModel();
            ifModel.setCondition("someCondition");
            ifModel.setLineNumber(42);

            // Mock the ModelInterpretationContext
            ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

            // Mock the Context (used only for logging inside the handler)
            Context context = Mockito.mock(Context.class);

            // Spy the handler so we can verify protected addInfo/addError calls
            IfModelHandler handler = Mockito.spy(new IfModelHandler());
            // The base class provides a setter for the context
            handler.setContext(context);

            // ----- Act -----------------------------------------------------------
            handler.handle(mic, ifModel);

            // ----- Assert --------------------------------------------------------
            // Verify that the model was pushed onto the stack
            Mockito.verify(mic).pushModel(ifModel);

            // The branch state should be TRUE because the mocked Condition evaluates true
            assertEquals(BranchState.TRUE, ifModel.getBranchState());

            // Verify that an informational message about the evaluation was added
            Mockito.verify(handler).addInfo(Mockito.argThat(msg ->
                    msg != null && msg.contains("evaluated to true") && msg.contains("someCondition")));
        }
    }
}
