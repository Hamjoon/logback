package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImportModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the ModelInterpretationContext that will be passed to the handler
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // Mock the Context that the ModelInterpretationContext returns
        Context context = mock(Context.class);
        when(mic.getContext()).thenReturn(context);

        // Mock the ImportModel (a subclass of Model) that carries the resource name
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getResource()).thenReturn("some-config.xml");

        // Create the handler under test
        ImportModelHandler handler = new ImportModelHandler();

        // Act ----------------------------------------------------------------
        handler.handle(mic, importModel);

        // Assert -------------------------------------------------------------
        // Verify that the resource string was passed to the interpretation routine
        InOrder inOrder = inOrder(mic);
        // First, the handler should have asked the MIC for its Context (already stubbed)
        inOrder.verify(mic).getContext();
        // Then it should have asked the MIC to interpret the imported resource
        inOrder.verify(mic).interpretModel("some-config.xml");
        // No other interactions should have occurred
        verifyNoMoreInteractions(mic, context, importModel);
    }
}
