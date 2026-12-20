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
        // Arrange
        ThenModelHandler handler = new ThenModelHandler();

        // Mock the ModelInterpretationContext and its collaborators
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context context = mock(Context.class);
        When(mic.getContext()).thenReturn(context);

        // Mock the IfModel that lives in the MIC and set its branch state to THEN
        IfModel ifModel = mock(IfModel.class);
        when(ifModel.getBranchState()).thenReturn(IfModel.BranchState.THEN);
        when(mic.getIfModel()).thenReturn(ifModel);

        // Mock the ThenModel that will be handled
        ThenModel thenModel = mock(ThenModel.class);
        // The handler may call getModel() on the ThenModel; make it return a generic Model
        Model dummyChild = mock(Model.class);
        when(thenModel.getModel()).thenReturn(dummyChild);

        // Act
        handler.handle(mic, thenModel);

        // Assert
        // Verify that the MIC had the correct sequence of calls:
        // 1. pushModel(thenModel)
        // 2. (potentially) handle the child model – we cannot verify internal recursion,
        //    but we can ensure that popModel() is called after processing.
        InOrder inOrder = inOrder(mic);
        inOrder.verify(mic).pushModel(thenModel);
        // The handler should eventually pop the model regardless of child processing
        inOrder.verify(mic).popModel();

        // Ensure no error was reported to the context
        verify(context, never()).addError(anyString(), anyInt(), any(Throwable.class));
    }

    // Helper to avoid static import clash with Mockito.when
    private static <T> OngoingStubbing<T> When(T methodCall) {
        return when(methodCall);
    }
}
