package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ImportModelHandler_handle_3_STest {

    @Test
    public void testHandleAddsErrorWhenResourceMissing() throws Exception {
        // Arrange: create the handler and mock collaborators
        ImportModelHandler handler = new ImportModelHandler();

        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(ctx);

        // ImportModel with an empty (missing) resource attribute
        ImportModel importModel = Mockito.mock(ImportModel.class);
        Mockito.when(importModel.getResource()).thenReturn("");

        // Act: invoke the method under test
        handler.handle(mic, importModel);

        // Assert: verify that an error was reported to the Context
        Mockito.verify(ctx).addError(Mockito.argThat(msg ->
                msg != null && msg.toLowerCase().contains("resource")));
    }
}
