package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange: a real Context (required by Condition evaluation)
        Context context = new ContextBase();

        // Mock the ModelInterpretationContext to supply the Context and capture push/pop calls
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);
        // pushObject and popObject are void – just stub them to do nothing
        Mockito.doNothing().when(mic).pushObject(Mockito.any());
        Mockito.doNothing().when(mic).popObject();

        // Mock an IfModel that returns a condition string that evaluates to true
        IfModel ifModel = Mockito.mock(IfModel.class);
        Mockito.when(ifModel.getCondition()).thenReturn("true");

        // Act: invoke the handler
        IfModelHandler handler = new IfModelHandler();
        handler.handle(mic, (Model) ifModel);

        // Assert: verify that the branch state TRUE was pushed and then popped
        InOrder inOrder = Mockito.inOrder(mic);
        inOrder.verify(mic).pushObject(IfModel.BranchState.TRUE);
        inOrder.verify(mic).popObject();
    }
}
