package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class IfModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws ModelHandlerException {
        // ----- common test fixtures -------------------------------------------------
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        IfModel ifModel = Mockito.mock(IfModel.class);
        Mockito.when(ifModel.getCondition()).thenReturn("someCondition");

        Condition condition = Mockito.mock(Condition.class);

        // ----- static mocking of PropertyEvalScriptBuilder ---------------------------
        try (MockedStatic<PropertyEvalScriptBuilder> mockedBuilder = Mockito.mockStatic(PropertyEvalScriptBuilder.class)) {
            mockedBuilder
                .when(() -> PropertyEvalScriptBuilder.buildCondition("someCondition", context))
                .thenReturn(condition);

            // ----- case 1: condition evaluates to true (THEN branch) -----------------
            Mockito.when(condition.evaluate(mic)).thenReturn(true);

            new IfModelHandler().postHandle(mic, ifModel);

            Mockito.verify(mic).setIfBranchState(IfModel.BranchState.THEN);
            Mockito.reset(mic); // clear interactions for the next case

            // ----- case 2: condition evaluates to false (ELSE branch) ----------------
            Mockito.when(condition.evaluate(mic)).thenReturn(false);

            new IfModelHandler().postHandle(mic, ifModel);

            Mockito.verify(mic).setIfBranchState(IfModel.BranchState.ELSE);
        }
    }
}
