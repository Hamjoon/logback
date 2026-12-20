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
 */
public class IfModelHandler_postHandle_4_STest {

    /**
     * Verifies that {@code postHandle} evaluates the {@link Condition} attached to an {@link IfModel}
     * and updates the model's {@link IfModel.BranchState} accordingly.
     */
    @Test
    public void testPostHandle() throws ModelHandlerException {
        // Mock the ModelInterpretationContext and its Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // -----------------------------------------------------------------
        // TRUE condition case
        // -----------------------------------------------------------------
        IfModel ifModelTrue = new IfModel();
        ifModelTrue.setCondition(new SimpleCondition(true));
        ifModelTrue.setBranchState(IfModel.BranchState.UNDECIDED);

        IfModelHandler handler = new IfModelHandler();
        handler.postHandle(mic, ifModelTrue);

        assertEquals("BranchState should be TRUE when condition evaluates to true",
                IfModel.BranchState.TRUE, ifModelTrue.getBranchState());

        // -----------------------------------------------------------------
        // FALSE condition case
        // -----------------------------------------------------------------
        IfModel ifModelFalse = new IfModel();
        ifModelFalse.setCondition(new SimpleCondition(false));
        ifModelFalse.setBranchState(IfModel.BranchState.UNDECIDED);

        handler.postHandle(mic, ifModelFalse);

        assertEquals("BranchState should be FALSE when condition evaluates to false",
                IfModel.BranchState.FALSE, ifModelFalse.getBranchState());
    }

    /**
     * Minimal {@link Condition} implementation that returns a predefined boolean value.
     */
    private static class SimpleCondition extends Condition {
        private final boolean result;

        SimpleCondition(boolean result) {
            this.result = result;
        }

        @Override
        public boolean evaluate(Context context) {
            return result;
        }

        // The following methods are required by the abstract base class but are not used in this test.
        @Override
        public void setContext(Context context) {
            // no-op
        }

        @Override
        public void setScript(String script) {
            // no-op
        }

        @Override
        public void setProperty(String property) {
            // no-op
        }
    }
}
