package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Mock static call to EnvUtil.isJaninoAvailable() to force the "Janino available" path
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);

            // Mock Context – required by the handler and the PropertyEvalScriptBuilder
            Context context = Mockito.mock(Context.class);

            // Mock ModelInterpretationContext – only pushModel and getContext are used
            ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
            Mockito.when(mic.getContext()).thenReturn(context);
            Mockito.doNothing().when(mic).pushModel(Mockito.any(Model.class));

            // Build an IfModel with a simple condition that Janino can compile.
            // The string "true" evaluates to a boolean true.
            IfModel ifModel = new IfModel();
            ifModel.setCondition("true");               // the condition to evaluate
            ifModel.setLineNumber(42);                  // arbitrary line number for logging

            // Create the handler using the constructor that requires a Context
            IfModelHandler handler = new IfModelHandler(context);

            // Execute the method under test
            handler.handle(mic, ifModel);

            // Verify that the model was pushed onto the interpretation stack
            Mockito.verify(mic).pushModel(ifModel);

            // The condition "true" should evaluate to true, therefore the branch state must be TRUE
            // Use the enum name to avoid compile‑time dependency on the exact constant name
            assertEquals("TRUE", ifModel.getBranchState().name());
        }
    }
}
