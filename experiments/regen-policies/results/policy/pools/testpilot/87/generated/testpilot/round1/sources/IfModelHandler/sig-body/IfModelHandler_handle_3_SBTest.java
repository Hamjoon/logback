package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link IfModelHandler#handle(ModelInterpretationContext, Model)} method.
 * The test verifies the happy‑path where Janino is present, the condition string is
 * non‑empty, the script can be compiled and evaluates to {@code true}.  After handling,
 * the {@link IfModel} must have its {@code branchState} set to {@code TRUE} and the
 * {@code ModelInterpretationContext} must have received the model via {@code pushModel}.
 */
public class IfModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- arrange -------------------------------------------------------
        // Mock the Context and the ModelInterpretationContext.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);
        // mic.pushModel should accept any Model without side effects.
        Mockito.doNothing().when(mic).pushModel(Mockito.any(Model.class));

        // Build a real IfModel with a simple, always‑true condition.
        IfModel ifModel = new IfModel();
        ifModel.setCondition("1 == 1");          // Janino can compile this.
        ifModel.setLineNumber(42);               // arbitrary line number for logging.

        // Create the handler and inject the mocked Context.
        IfModelHandler handler = new IfModelHandler();
        handler.setContext(mockContext);         // ModelHandlerBase provides this setter.

        // ----- act -----------------------------------------------------------
        handler.handle(mic, ifModel);

        // ----- assert ---------------------------------------------------------
        // Verify that the model was pushed onto the interpretation context.
        Mockito.verify(mic).pushModel(ifModel);

        // The condition evaluates to true, therefore the branch state must be TRUE.
        assertEquals("BranchState should be TRUE after a true condition",
                IfModel.BranchState.TRUE, ifModel.getBranchState());
    }
}
