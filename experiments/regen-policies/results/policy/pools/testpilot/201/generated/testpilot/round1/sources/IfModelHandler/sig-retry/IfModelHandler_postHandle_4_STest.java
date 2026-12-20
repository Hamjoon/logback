package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link IfModelHandler#postHandle(ModelInterpretationContext, Model)}.
 *
 * The {@link IfModel} now stores the condition as a {@code String} (a script) rather than a
 * {@link Condition} instance.  The {@link IfModelHandler} evaluates that script using the
 * {@link Condition} infrastructure.  This test supplies simple scripts – {@code "true"} and
 * {@code "false"} – which the default {@link Condition} implementation can evaluate
 * without any external dependencies.
 *
 * The {@link IfModelHandler} constructor also requires a {@link Context} instance; a mock
 * context is supplied via Mockito.
 */
public class IfModelHandler_postHandle_4_STest {

    /**
     * Verifies that {@code postHandle} evaluates the {@link Condition} attached to an {@link IfModel}
     * and updates the model's {@link IfModel.BranchState} accordingly.
     */
    @Test
    public void testPostHandle() throws ModelHandlerException {
        // -----------------------------------------------------------------
        // Arrange – common test fixtures
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // -----------------------------------------------------------------
        // TRUE condition case
        // -----------------------------------------------------------------
        IfModel ifModelTrue = new IfModel();
        // In the current Logback API the condition is a script (String)
        ifModelTrue.setCondition("true");
        ifModelTrue.setBranchState(IfModel.BranchState.UNDECIDED);

        IfModelHandler handler = new IfModelHandler(mockContext);
        handler.postHandle(mic, ifModelTrue);

        assertEquals("BranchState should be TRUE when condition evaluates to true",
                IfModel.BranchState.TRUE, ifModelTrue.getBranchState());

        // -----------------------------------------------------------------
        // FALSE condition case
        // -----------------------------------------------------------------
        IfModel ifModelFalse = new IfModel();
        ifModelFalse.setCondition("false");
        ifModelFalse.setBranchState(IfModel.BranchState.UNDECIDED);

        handler.postHandle(mic, ifModelFalse);

        assertEquals("BranchState should be FALSE when condition evaluates to false",
                IfModel.BranchState.FALSE, ifModelFalse.getBranchState());
    }
}
