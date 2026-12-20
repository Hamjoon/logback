package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ThenModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange ------------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // mic reports that the model stack is NOT empty
        when(mic.isModelStackEmpty()).thenReturn(false);

        // Mock the parent IfModel
        IfModel ifModel = mock(IfModel.class);
        // Return a branch state that is NOT IF_BRANCH (e.g., ELSE_BRANCH)
        // The actual enum values are defined inside IfModel, we use any value different from IF_BRANCH
        // For safety we use a real enum constant if available, otherwise we mock the method.
        // Here we simply mock the method to return null (which is != IF_BRANCH)
        when(ifModel.getBranchState()).thenReturn(null);
        // mic.peekModel() should return this IfModel
        when(mic.peekModel()).thenReturn(ifModel);

        // Spy the ThenModel to verify deepMarkAsSkipped() is invoked
        ThenModel thenModel = spy(new ThenModel());

        // Create the handler and give it a dummy Context (required by ModelHandlerBase)
        ThenModelHandler handler = new ThenModelHandler();
        handler.setContext(mock(Context.class));

        // Act ----------------------------------------------------------------
        handler.handle(mic, thenModel);

        // Assert -------------------------------------------------------------
        // Verify that deepMarkAsSkipped() was called exactly once
        verify(thenModel, times(1)).deepMarkAsSkipped();

        // Verify that markAsSkipped() was NOT called (since the parent is an IfModel)
        verify(thenModel, never()).markAsSkipped();

        // Verify the interaction order with the context (optional but ensures logic flow)
        InOrder inOrder = inOrder(mic, thenModel);
        inOrder.verify(mic).isModelStackEmpty();
        inOrder.verify(mic).peekModel();
        inOrder.verify(thenModel).deepMarkAsSkipped();
    }
}
