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

public class ThenModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the Logback Context that is required by the handler
        Context context = mock(Context.class);

        // ThenModelHandler needs a Context in its constructor
        ThenModelHandler handler = new ThenModelHandler(context);

        // Create a real ModelInterpretationContext and spy on it so we can
        // verify the push/pop calls while still using its real behaviour.
        ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));

        // -----------------------------------------------------------------
        // Mock the IfModel that lives inside the MIC and set its branch state
        // -----------------------------------------------------------------
        IfModel ifModel = mock(IfModel.class);
        // The enum value that triggers the THEN‑branch
        when(ifModel.getBranchState()).thenReturn(IfModel.BranchState.THEN);
        // Make the MIC return our mocked IfModel
        doReturn(ifModel).when(mic).getIfModel();

        // -----------------------------------------------------------------
        // Mock the ThenModel that will be handled
        // -----------------------------------------------------------------
        ThenModel thenModel = mock(ThenModel.class);
        Model dummyChild = mock(Model.class);
        when(thenModel.getModel()).thenReturn(dummyChild);

        // The handler will ask the MIC to handle the child model; we stub it
        // to do nothing (we only care about push/pop ordering here).
        doNothing().when(mic).handle(dummyChild);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.handle(mic, thenModel);

        // -----------------------------------------------------------------
        // Assert – verify the correct order of push/pop on the MIC
        // -----------------------------------------------------------------
        InOrder inOrder = inOrder(mic);
        inOrder.verify(mic).pushModel(thenModel);
        inOrder.verify(mic).popModel();

        // -----------------------------------------------------------------
        // Ensure the Context did not receive any error reports
        // -----------------------------------------------------------------
        verify(context, never()).addError(anyString());
    }
}
