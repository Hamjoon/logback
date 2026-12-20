package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.Condition;               // <-- correct Condition import
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link IfModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
public class IfModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws ModelHandlerException {
        // Mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // The handler will call mic.getContext() – stub it to return our mock context
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // Mock a Condition that evaluates to true
        Condition condition = Mockito.mock(Condition.class);
        Mockito.when(condition.evaluate(any(Context.class))).thenReturn(true);

        // Mock an IfModel that returns the above condition
        IfModel ifModel = Mockito.mock(IfModel.class);
        Mockito.when(ifModel.getCondition()).thenReturn(condition);

        // Create the handler under test (constructor requires a Context)
        IfModelHandler handler = new IfModelHandler(mockContext);

        // Invoke the method under test
        handler.postHandle(mic, ifModel);

        // Verify the interaction order and arguments
        InOrder inOrder = Mockito.inOrder(mic);
        // First the IfModel itself is pushed onto the stack
        inOrder.verify(mic).pushObject(ifModel);
        // Then the branch state corresponding to the condition result (THEN for true)
        inOrder.verify(mic).pushObject(IfModel.BranchState.THEN);

        // No other interactions should have occurred
        inOrder.verifyNoMoreInteractions();
    }
}
