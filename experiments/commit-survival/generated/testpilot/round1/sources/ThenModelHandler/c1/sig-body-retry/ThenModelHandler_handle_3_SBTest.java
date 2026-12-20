package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.mockito.Mockito.*;

public class ThenModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: mock the interpretation context to behave as if there is a parent IfModel
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.isModelStackEmpty()).thenReturn(false);

        // Mock an IfModel whose branch state is NOT IF_BRANCH (null works for this purpose)
        IfModel parentIfModel = mock(IfModel.class);
        when(parentIfModel.getBranchState()).thenReturn(null); // not IF_BRANCH
        when(mic.peekModel()).thenReturn(parentIfModel);

        // Mock the ThenModel we are going to handle
        ThenModel thenModel = mock(ThenModel.class);

        // Mock a Context required by ThenModelHandler constructor
        Context context = mock(Context.class);

        // Act: invoke the handler
        ThenModelHandler handler = new ThenModelHandler(context);
        handler.handle(mic, thenModel);

        // Assert: deepMarkAsSkipped should be called, markAsSkipped should not
        verify(thenModel, times(1)).deepMarkAsSkipped();
        verify(thenModel, never()).markAsSkipped();
    }
}
