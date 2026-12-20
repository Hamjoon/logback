package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class ThenModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange
        Context mockContext = mock(Context.class);
        ThenModelHandler handler = new ThenModelHandler(mockContext);

        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        ThenModel thenModel = mock(ThenModel.class);
        IfModel ifModel = mock(IfModel.class);

        // mic reports that the model stack is not empty
        when(mic.isModelStackEmpty()).thenReturn(false);
        // The parent model on the stack is an IfModel
        when(mic.peekModel()).thenReturn(ifModel);
        // The IfModel is in a branch state other than IF_BRANCH
        when(ifModel.getBranchState()).thenReturn(IfModel.BranchState.ELSE_BRANCH);

        // Act
        handler.handle(mic, thenModel);

        // Assert
        // The thenModel should be deep‑marked as skipped
        verify(thenModel, times(1)).deepMarkAsSkipped();
        // It must NOT be marked as skipped via the simple method
        verify(thenModel, never()).markAsSkipped();
        // No other interactions with thenModel
        verifyNoMoreInteractions(thenModel);
    }
}
